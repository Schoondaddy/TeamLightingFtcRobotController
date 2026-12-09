package org.firstinspires.ftc.teamcode.drivercontrol;

import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.applyDeadzone;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.multiAbsMax;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.quadraticScale;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.LM2TeleOp;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughForward;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughIdle;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughReverse;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakeReverse;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.ShootState;


public class LM2Control extends DriverControl<LM2Board, LM2TeleOp> {
    private boolean validShot = false;
    /** Toggles Slow Mode */
    private final double HACoeff = 0.0016048838245685203;
    private final double HAIntercept = 0.30236854762302606;
    private final double FWCoeff = 5.748051104485917;
    private final double FWIntercept = 2019.7098889481729 ;
    private boolean killSwitch;
    /** The amount of time (seconds) the touchpad needs to be held in order to flip the kill switch*/
    private double killSwitchHoldTime;
    /** The theoretical voltage the robot should have */
    private double nominalVoltage;
    /** The actual voltage the robot has */
    private double currentVoltage;
    private double flywheelVelocity;
    /** Toggles field centric drive */
    private boolean fieldCentric;
    private boolean depollinatorDeployed;
    private boolean pedroBreak;
    public ElapsedTime matchTimer;
    private Pose[] aimPoints;
    private Pose targetPose;
    private Pose currentPose;
    private Pose lockedPose;
    private double angleToTarget;
    private Follower follower;
    private boolean shootingLock;
    private ElapsedTime killSwitchTimer;
    @Override
    public void init(Telemetry telemetry, LM2Board board, LM2TeleOp opMode, Gamepad gamepad1, Gamepad gamepad2) {
        this.board = board;
        this.opMode = opMode;
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
        this.telemetry = telemetry;

        killSwitch = false;
        killSwitchHoldTime = 3.0;
        nominalVoltage = 12.0;
        currentVoltage = nominalVoltage;
        matchTimer = new ElapsedTime();
        flywheelVelocity = 2300.0;
        fieldCentric = true;
        aimPoints = new Pose[]{new Pose(58, 86.5), new Pose(58, 53.5)};
    }

    @Override
    public void start() {
        depollinatorDeployed = false;
        board.retractDepollinator();
        board.deployBlocker();
        board.setAimServoPosition(0.5);
        board.setFlywheelMotor1Vel(flywheelVelocity);
        board.setFlywheelMotor2Vel(flywheelVelocity);
        follower = opMode.follower;
        killSwitchTimer = new ElapsedTime();
    }

    @Override
    public void loop() {
        currentPose = follower.pose();
        currentVoltage = board.getCachedVoltage();
        if (currentPose.y() > 70.0) {
            targetPose = aimPoints[0];
        } else {
            targetPose = aimPoints[1];
        }

        telemetry.addData("X: ", targetPose.x());
        telemetry.addData("Y: ", targetPose.y());

        //kill switch
        if (gamepad2.touchpadWasPressed()) {
            killSwitchTimer.reset();
        }
        if (gamepad2.touchpad) {
            gamepad2.rumbleBlips(3);
            if (killSwitchTimer.seconds() > killSwitchHoldTime) {
                killSwitch = !killSwitch;
                board.flipKillSwitch();
                gamepad1.rumbleBlips(3);
                gamepad2.rumbleBlips(3);
            }
        }
        if (killSwitch) {
            return;
        }

        //dynamic flywheel speed
        double dist = currentPose.distance(targetPose);

        board.setAimServoPosition(0.456424/(1+Math.exp(-(-0.368842 * dist + 20.98594))));
        flywheelVelocity = 0.265384 * Math.pow(dist, 2) - 16.07135 * dist + 2371.30367;
        flywheelVelocity = Math.round(flywheelVelocity / 20) * 20;
        telemetry.addData("Target FW velocity:", flywheelVelocity);
        board.setFlywheelMotor1Vel(flywheelVelocity);
        board.setFlywheelMotor2Vel(flywheelVelocity);

        //shooting lock toggle
        if (shootingLock) {
            lockedDCLogic();
        } else {
            defaultDCLogic();
        }


        telemetry.addData("TPS: ", board.getFlywheelMotor1Vel());
    }

    private void defaultDCLogic() {
        handleDrivetrain();
        handlePassthrough();
        if (gamepad1.yWasPressed()) {
            depollinatorDeployed = !depollinatorDeployed;
            if (depollinatorDeployed) {
                board.deployDepollinator();
            } else {
                board.retractDepollinator();
            }
        }
        if (gamepad1.aWasPressed()) {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughIdle.class);

            angleToTarget = Math.atan2(targetPose.y() - currentPose.y(), targetPose.x() - currentPose.x());
            shootingLock = true;
            validShot = false;
            lockedPose = new Pose(currentPose.x(), currentPose.y(), angleToTarget);
            follower.hold(lockedPose);
        }
    }

    private void lockedDCLogic() {
        Velocity velocity = follower.velocity();
        if (Math.sqrt(Math.pow(velocity.vx, 2) + Math.pow(velocity.vy, 2)) > 5.0) {
            angleToTarget = Math.atan2(targetPose.y() - currentPose.y(), targetPose.x() - currentPose.x());
            lockedPose = new Pose(currentPose.x(), currentPose.y(), angleToTarget);
        }
        follower.hold(lockedPose);
        telemetry.addData("CP: ", currentPose);
        telemetry.addData("LP: ", lockedPose);
        /*
        double actualFlywheel1Velocity = board.getFlywheelMotor1Vel();
        double actualFlywheel2Velocity = board.getFlywheelMotor2Vel();

        if (Math.abs(flywheelVelocity - actualFlywheel1Velocity) < 50 && Math.abs(flywheelVelocity - actualFlywheel2Velocity) < 50 && follower.pose().heading() - angleToTarget < 0.1) {
            if (!validShot) {
                board.retractBlocker();
                opMode.intakePassthroughStateMachine.transitionState(ShootState.class);
                validShot = true;
            }
            telemetry.addData("Valid Shot", true);

        } else {
            telemetry.addData("Valid Shot", false);
        }
        */

        if (gamepad1.xWasPressed()) {
            board.retractBlocker();
            opMode.intakePassthroughStateMachine.transitionState(ShootState.class);
        } else if (gamepad1.xWasReleased()) {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughIdle.class);

            board.deployBlocker();
        }

        //clean into regular list when possible
        if (gamepad1.aWasPressed() || Math.abs(gamepad1.left_stick_x) > 0.9 || Math.abs(gamepad1.left_stick_y) > 0.9) {
            board.deployBlocker();
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughForward.class);
            angleToTarget = 0.0;
            shootingLock = false;
            validShot = false;
            follower.stop();
        }
    }

    private void handlePassthrough() {
        if (gamepad1.x) {
            opMode.intakePassthroughStateMachine.transitionState(ShootState.class);
        } else if (gamepad1.right_bumper) {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughReverse.class);
        } else if (gamepad1.left_bumper) {
            opMode.intakePassthroughStateMachine.transitionState(IntakeReverse.class);
        } else {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughForward.class);
        }
    }
    /**
     * Helper method used to handle the drive train and its logic
     * <p>Applies a deadzone to input, quadratically scales input, compensates for voltage,
     * normalizes motors, and applies Slow Mode </p>
     */
    private void handleDrivetrain() {
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );
        ManualDrive.driveOrHold(follower, powers);
    }


    /** Adjusts for voltage, scaling up power if voltage is below the norm, scaling down if above
     *
     * @param value an input, typically within {@code [-1, -1]}
     * @return returns the scaled and clamped value
     */
    private double voltageClamp(double value) {
        double compFactor = nominalVoltage / currentVoltage;
        return Math.min(1.0, Math.max(-1.0, compFactor * value));
    }
}


