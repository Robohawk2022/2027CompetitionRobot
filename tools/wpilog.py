#!/usr/bin/env python3
"""Reads WPILib .wpilog files for post-match debugging (/match-debug skill).

Run with the MCP venv, which has wpiutil:
    .mcp-server/venv/bin/python tools/wpilog.py <command> <file.wpilog> [options]

Commands:
    entries  FILE [--grep PAT]                    list entry names, types, sample counts
    summary  FILE                                 duration, modes, battery, brownouts, console errors
    series   FILE NAME [--from S] [--to S] [--every N]   timestamped values of one entry
    around   FILE --at S [--span S] [--grep PAT]  min/max of numeric entries near a time (e.g. a brownout)
    console  FILE [--grep PAT] [--from S] [--to S]  console/message lines with timestamps

Times are seconds since the start of the log. Entry names differ by year and by how a robot
logs them, so use `entries` first when a name below isn't found; nothing here is required to exist.
"""
import argparse
import re
import sys
from collections import defaultdict

from wpiutil.log import DataLogReader

BATTERY = ("/power/batteryVolts", "systemStats/batteryVoltage", "NT:/Power/BatteryVolts")
BROWNOUT_FLAG = "/power/brownedOut"
MODE_ENTRIES = ("DS:enabled", "DS:autonomous", "DS:test", "DS:estop", "DS:fmsAttached", "DS:dsAttached")
CONSOLE = ("console", "messages", "/console")


def read(path):
    """Returns (names, types, records) where records is a list of (t_seconds, entry_name, value)."""
    reader = DataLogReader(path)
    if not reader:
        sys.exit(f"{path}: not a valid wpilog file")
    names, types, records = {}, {}, []
    for rec in reader:
        if rec.isStart():
            d = rec.getStartData()
            names[d.entry], types[d.entry] = d.name, d.type
            continue
        if rec.isControl() or rec.getEntry() not in names:
            continue
        # decode now: the record object is only valid until the reader advances
        records.append((rec.getTimestamp() / 1e6, names[rec.getEntry()], value(rec, types[rec.getEntry()])))
    t0 = min((t for t, _, _ in records), default=0)
    return names, types, [(t - t0, n, v) for t, n, v in records]


def value(rec, typ):
    try:
        if typ == "double":
            return rec.getDouble()
        if typ == "float":
            return rec.getFloat()
        if typ == "int64":
            return rec.getInteger()
        if typ == "boolean":
            return rec.getBoolean()
        if typ == "string":
            return rec.getString()
        if typ == "double[]":
            return list(rec.getDoubleArray())
    except Exception:
        pass
    return None


def by_name(records):
    d = defaultdict(list)
    for t, n, v in records:
        d[n].append((t, v))
    return d


def cmd_entries(a):
    names, types, records = read(a.file)
    counts = defaultdict(int)
    for _, n, _ in records:
        counts[n] += 1
    for n in sorted(set(names.values())):
        if a.grep and not re.search(a.grep, n, re.I):
            continue
        typ = next(types[e] for e, nm in names.items() if nm == n)
        print(f"{n}\t{typ}\t{counts[n]}")


def cmd_summary(a):
    _, _, records = read(a.file)
    d = by_name(records)
    end = records[-1][0] if records else 0
    print(f"duration: {end:.1f} s, entries: {len(d)}, records: {len(records)}")

    for n in MODE_ENTRIES:
        if n in d:
            changes = [(t, v) for i, (t, v) in enumerate(d[n]) if i == 0 or v != d[n][i - 1][1]]
            print(f"{n}: " + ", ".join(f"{t:.1f}s={v}" for t, v in changes[:12]))

    bat = next((d[n] for n in BATTERY if n in d), None)
    if bat:
        vals = [v for _, v in bat if isinstance(v, (int, float))]
        low_t, low_v = min(bat, key=lambda x: x[1])
        print(f"battery: min {low_v:.2f} V at {low_t:.1f}s, avg {sum(vals)/len(vals):.2f} V, "
              f"under 8 V for {sum(1 for v in vals if v < 8.0) / len(vals) * 100:.1f}% of samples, "
              f"under 7 V for {sum(1 for v in vals if v < 7.0)} samples")
    else:
        print("battery: no entry found (is PowerLog.start() enabled in Robot.java? see `entries --grep volt`)")

    if BROWNOUT_FLAG in d:
        rising = [t for i, (t, v) in enumerate(d[BROWNOUT_FLAG]) if v and (i == 0 or not d[BROWNOUT_FLAG][i - 1][1])]
        print(f"brownouts: {len(rising)} at " + ", ".join(f"{t:.1f}s" for t in rising[:10]))

    for n in ("/can/utilizationPct", "/can/busOffCount", "/can/txFullCount", "/can/rxErrorCount", "/can/txErrorCount"):
        if n in d:
            vals = [v for _, v in d[n] if isinstance(v, (int, float))]
            print(f"{n}: max {max(vals):g}, last {vals[-1]:g}")

    for n in CONSOLE:
        if n in d:
            bad = [(t, v) for t, v in d[n] if isinstance(v, str) and re.search(r"error|warn|exception|overrun|brownout", v, re.I)]
            print(f"console errors/warnings: {len(bad)}")
            for t, v in bad[:15]:
                print(f"  {t:8.2f}s {v.strip()[:160]}")
            break


def cmd_series(a):
    _, _, records = read(a.file)
    rows = [(t, v) for t, n, v in records if n == a.name and (a.t_from is None or t >= a.t_from)
            and (a.t_to is None or t <= a.t_to)]
    if not rows:
        sys.exit(f"no data for {a.name}; try: entries --grep <part of the name>")
    for i, (t, v) in enumerate(rows):
        if i % a.every == 0:
            print(f"{t:.3f}\t{v}")


def cmd_around(a):
    _, _, records = read(a.file)
    lo, hi = a.at - a.span, a.at + a.span
    rng = {}
    for t, n, v in records:
        if a.grep and not re.search(a.grep, n, re.I):
            continue
        if lo <= t <= hi and isinstance(v, (int, float)) and not isinstance(v, bool):
            r = rng.setdefault(n, [v, t, v, t])
            if v < r[0]:
                r[0], r[1] = v, t
            if v > r[2]:
                r[2], r[3] = v, t
    print(f"window {lo:.1f}s .. {hi:.1f}s: min (time) .. max (time) per numeric entry, biggest swing first")
    for n, (mn, tmn, mx, tmx) in sorted(rng.items(), key=lambda kv: -(kv[1][2] - kv[1][0]))[:40]:
        print(f"  {n}: {mn:g} ({tmn:.2f}s) .. {mx:g} ({tmx:.2f}s)")


def cmd_console(a):
    _, _, records = read(a.file)
    for t, n, v in records:
        if n in CONSOLE and isinstance(v, str) and (not a.grep or re.search(a.grep, v, re.I)) \
                and (a.t_from is None or t >= a.t_from) and (a.t_to is None or t <= a.t_to):
            print(f"{t:8.2f}s {v.rstrip()[:200]}")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = p.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("entries"); s.add_argument("file"); s.add_argument("--grep"); s.set_defaults(fn=cmd_entries)
    s = sub.add_parser("summary"); s.add_argument("file"); s.set_defaults(fn=cmd_summary)
    s = sub.add_parser("series"); s.add_argument("file"); s.add_argument("name")
    s.add_argument("--from", dest="t_from", type=float); s.add_argument("--to", dest="t_to", type=float)
    s.add_argument("--every", type=int, default=1); s.set_defaults(fn=cmd_series)
    s = sub.add_parser("around"); s.add_argument("file"); s.add_argument("--at", type=float, required=True)
    s.add_argument("--span", type=float, default=1.0); s.add_argument("--grep"); s.set_defaults(fn=cmd_around)
    s = sub.add_parser("console"); s.add_argument("file"); s.add_argument("--grep")
    s.add_argument("--from", dest="t_from", type=float); s.add_argument("--to", dest="t_to", type=float)
    s.set_defaults(fn=cmd_console)
    a = p.parse_args()
    a.fn(a)


if __name__ == "__main__":
    main()
