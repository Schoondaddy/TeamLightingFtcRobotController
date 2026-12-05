package org.firstinspires.ftc.teamcode.states.intakepassthrough;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.LM2TeleOp;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

/** Intake state for intake */
public abstract class IntakePassthroughState extends RobotState<LM2Board, LM2TeleOp> {
    private final double INTAKE_POWER;
    private final double PASSTHROUGH_POWER;

    public IntakePassthroughState(double INTAKE_POWER, double PASSTHROUGH_POWER) {
        super(StateCategory.INTAKE_PASSTHROUGH);
        this.INTAKE_POWER = INTAKE_POWER;
        this.PASSTHROUGH_POWER = PASSTHROUGH_POWER;
    }

    @Override
    public void onStateLoop() {
        board.cacheIntakeMotorPower(INTAKE_POWER);
        board.cachePassthroughMotorPower(PASSTHROUGH_POWER);
    }

    /** Power lerp smoothing */
    private double lerpPower(double current, double target, double stepFactor) {
        return current + (target - current) * stepFactor;
    }
}
