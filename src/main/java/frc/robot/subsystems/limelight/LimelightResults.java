package frc.robot.subsystems.limelight;

import frc.robot.util.Dash;


public class LimelightResults {

    long ambiguous;
    long tooFar;
    long noEstimate;
    long noTags;
    long tagNotVisible;
    long poseOutsideField;
    long poseJumpTooBig;
    long lowConfidence;
    long highConfidence;
    long mediumConfidence;
    boolean validEstimate;

    public void addToDashboard(Dash.Builder builder) {
        builder.addInteger("Results/ErrNoEstimate", () -> noEstimate);
        builder.addInteger("Results/ErrTagNotVisible", () -> tagNotVisible);
        builder.addInteger("Results/ErrNoTags", () -> noEstimate);
        builder.addInteger("Results/ErrOutsideField", () -> poseOutsideField);
        builder.addInteger("Results/ErrTooFar", () -> poseJumpTooBig);
        builder.addInteger("Results/ConfLow", () -> lowConfidence);
        builder.addInteger("Results/ConfMed", () -> mediumConfidence);
        builder.addInteger("Results/ConfHigh", () -> highConfidence);
    }

    public void ambiguous() {
        ambiguous++;
        validEstimate = false;
    }

    public void tooFar() {
        tooFar++;
        validEstimate = false;
    }

    public void noEstimate() {
        noEstimate++;
        validEstimate = false;
    }
    
    public void noTags() {
        noTags++;
        validEstimate = false;
    }

    public void tagNotVisible() {
        tagNotVisible++;
        validEstimate = false;
    }
    
    public void poseOutsideField() {
        poseOutsideField++;
        validEstimate = false;
    }
    
    public void poseJumpTooBig() {
        poseJumpTooBig++;
        validEstimate = false;
    }
    
    public void lowConfidence() {
        lowConfidence++;
        validEstimate = true;
    }
    
    public void highConfidence() {
        highConfidence++;
        validEstimate = true;
    }
    
    public void mediumConfidence() {
        mediumConfidence++;
        validEstimate = true;
    }
}
