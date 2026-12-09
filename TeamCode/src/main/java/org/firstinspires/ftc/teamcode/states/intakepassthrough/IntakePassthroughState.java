package org.firstinspires.ftc.teamcode.states.intakepassthrough;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.LM2TeleOp;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

/** Intake state for intake */
public abstract class IntakePassthroughState extends RobotState<LM2Board, LM2TeleOp> {
    /** Maximum/target intake power level set by the state */
    private final double INTAKE_POWER;
    /** Maximum/target passthrough power level set by the state */
    private final double PASSTHROUGH_POWER;
    private final boolean FLICKERS_PASSTHROUGH;
    /** Length of passthrough on/off cycles */
    private final double PASSTHROUGH_CYCLE_TIME = 1.0;
    /** Percent (expressed as decimal) of cycle passthrough is powered on */
    private final double PASSTHROUGH_ON_RATIO = 0.25;

    private ElapsedTime time;
    private double startTime;

    public IntakePassthroughState(double INTAKE_POWER, double PASSTHROUGH_POWER, boolean FLICKERS_PASSTHROUGH) {
        super(StateCategory.INTAKE_PASSTHROUGH);
        this.INTAKE_POWER = INTAKE_POWER;
        this.PASSTHROUGH_POWER = PASSTHROUGH_POWER;
        this.FLICKERS_PASSTHROUGH = FLICKERS_PASSTHROUGH;

        this.time = new ElapsedTime();
    }

    @Override
    public void onStateStart() {
        board.cacheIntakeMotorPower(INTAKE_POWER);
        board.cachePassthroughMotorPower(PASSTHROUGH_POWER);

        startTime = time.time();
    }

    @Override
    public void onStateLoop() {
        board.cacheIntakeMotorPower(INTAKE_POWER);

        if (time.time() > PASSTHROUGH_CYCLE_TIME * PASSTHROUGH_ON_RATIO && FLICKERS_PASSTHROUGH) {
            if ((time.time() - startTime) % PASSTHROUGH_CYCLE_TIME < PASSTHROUGH_CYCLE_TIME * PASSTHROUGH_ON_RATIO) {
                board.setPassthroughMotorPower(PASSTHROUGH_POWER);
            } else {
                board.setPassthroughMotorPower(0.0);
            }
        } else {
            board.cachePassthroughMotorPower(PASSTHROUGH_POWER);
        }
    }

    /** Power lerp smoothing */
    private double lerpPower(double current, double target, double stepFactor) {
        return current + (target - current) * stepFactor;
    }
}
