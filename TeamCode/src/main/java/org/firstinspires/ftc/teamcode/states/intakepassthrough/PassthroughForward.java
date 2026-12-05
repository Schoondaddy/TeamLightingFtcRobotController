package org.firstinspires.ftc.teamcode.states.intakepassthrough;

/** Intake state for intake and passthrough*/
public class PassthroughForward extends IntakePassthroughState {
    public PassthroughForward() {
        super(0.0, 0.75);
    }

    @Override
    public void onStateStart() {telemetry.addData("Intake: ", "Forward");}

    @Override
    public void onStateEnd() {}
}
