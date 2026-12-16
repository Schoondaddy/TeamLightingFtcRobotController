package org.firstinspires.ftc.teamcode.states.intakepassthrough;

/** Intake passthrough state for shooting
 *  Identical to IntakePassthroughForward, except without passthrough flickering */
public class IntakePassthroughShoot extends IntakePassthroughState {
    public IntakePassthroughShoot() {
        super(0.75, 0.75, false);
    }

    @Override
    public void onStateStart() {telemetry.addData("Intake: ", "Forward");}

    @Override
    public void onStateEnd() {}
}
