package org.firstinspires.ftc.teamcode.drivercontrol;

import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.applyDeadzone;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.multiAbsMax;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.quadraticScale;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.LM0TeleOp;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;
import org.firstinspires.ftc.teamcode.states.StateMachine;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakeForward;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthrough;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughForward;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughIdle;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughReverse;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughState;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakeReverse;

import java.util.HashMap;


public class LM2Control extends DriverControl<LM2Board, LM0TeleOp> {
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
    private Pose targetPose;
    private double targetX;
    private double targetY;
    private Pose currentPose;
    private Follower follower;
    private Pose aimPose;
    private boolean shootingLock;
    private ElapsedTime killSwitchTimer;
    @Override
    public void init(Telemetry telemetry, LM2Board board, LM0TeleOp opMode, Gamepad gamepad1, Gamepad gamepad2) {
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
        flywheelVelocity = 2500.0;
        fieldCentric = true;
        targetPose = opMode.blueHivePose;
        targetX = targetPose.x();
        targetY = targetPose.y();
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
        //kill switch
        if (gamepad2.touchpadWasPressed()) {
            killSwitchTimer.reset();
        }
        if (gamepad2.touchpad) {
            gamepad2.rumbleBlips(3);
            //telemetry.addData("Pressed time", killSwitchTimer);
            if (killSwitchTimer.seconds() > killSwitchHoldTime) {
                killSwitch = !killSwitch;
                board.flipKillSwitch();
                board.flipKillSwitch();
                gamepad1.rumbleBlips(3);
                gamepad2.rumbleBlips(3);
            }
        }
        if (killSwitch) {
            return;
        }

        currentPose = follower.pose();
        currentVoltage = board.getCachedVoltage();

        //dynamic flywheel speed
        double dist = currentPose.distance(targetPose);
        board.setAimServoPosition(dist * HACoeff + HAIntercept);
        flywheelVelocity = dist * FWCoeff + FWIntercept;
        flywheelVelocity = Math.round(flywheelVelocity / 20) * 20;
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
    private void lockedDCLogic() {
        double actualFlywheel1Velocity = board.getFlywheelMotor1Vel();
        double actualFlywheel2Velocity = board.getFlywheelMotor2Vel();

        if (Math.abs(flywheelVelocity - actualFlywheel1Velocity) < 30 && Math.abs(flywheelVelocity - actualFlywheel2Velocity) < 30) {
            telemetry.addData("Valid Shot", true);
        } else {
            telemetry.addData("Valid Shot", false);
        }

        if (gamepad1.xWasPressed()) {
            board.retractBlocker();
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughForward.class);

        } else if (gamepad1.xWasReleased()) {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughIdle.class);

            board.deployBlocker();
        }

        //clean into regular list when possible
        if (gamepad1.aWasPressed() || (Math.abs(gamepad1.left_stick_x) > 0.4) || (Math.abs(gamepad1.left_stick_y) > 0.4) || (Math.abs(gamepad1.right_stick_x) > 0.4) || (Math.abs(gamepad1.right_stick_y) > 0.4)) {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughIdle.class);
            shootingLock = !shootingLock;
            follower.stop();
        }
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
            shootingLock = true;

            double angleToTarget = Math.atan2(targetY - currentPose.y(), targetX - currentPose.x());
            aimPose = new Pose(currentPose.x(), currentPose.y(), angleToTarget);
            follower.hold(aimPose);
        }
    }
    private void handlePassthrough() {
        if (gamepad1.right_trigger > 0.1 || gamepad1.x) {
            //for x shooting and right trigger omni-intake
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughForward.class);
        } else if (gamepad1.right_bumper) {
            //for outtake
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughReverse.class);
        } else if (gamepad1.left_trigger > 0.1) {
            opMode.intakePassthroughStateMachine.transitionState(IntakeForward.class);
        } else if (gamepad1.left_bumper) {
            opMode.intakePassthroughStateMachine.transitionState(IntakeReverse.class);
        } else {
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughIdle.class);
        }
    }
    /**
     * Helper method used to handle the drive train and its logic
     * <p>Applies a deadzone to input, quadratically scales input, compensates for voltage,
     * normalizes motors, and applies Slow Mode </p>
     */
    private void handleDrivetrain() {
        double axial;
        double lateral;
        double yaw;
        axial = -quadraticScale(applyDeadzone(gamepad1.left_stick_y, 0.05));
        lateral = quadraticScale(applyDeadzone(gamepad1.left_stick_x, 0.05));
        yaw = quadraticScale(applyDeadzone(gamepad1.right_stick_x, 0.05));

        if (fieldCentric) {
            double theta = -board.getCurrentFTCPose().getHeading(AngleUnit.RADIANS) + Math.PI;
            theta = theta < 2*Math.PI ? theta : theta- 2 * Math.PI;
            double tempLateral = lateral * Math.cos(theta) - axial * Math.sin(theta);
            double tempAxial   = lateral * Math.sin(theta) + axial * Math.cos(theta);

            lateral = tempLateral;
            axial = tempAxial;

        }

        currentVoltage = board.getCachedVoltage();

        double flPower = axial + lateral + yaw;
        double frPower = axial - lateral - yaw;
        double blPower = axial - lateral + yaw;
        double brPower = axial + lateral - yaw;


        double max = multiAbsMax(flPower, frPower, blPower, brPower);

        if (max  > 1.0) {
            flPower /= max;
            frPower /= max;
            blPower /= max;
            brPower /= max;
        }

        flPower = voltageClamp(flPower);
        frPower = voltageClamp(frPower);
        blPower = voltageClamp(blPower);
        brPower = voltageClamp(brPower);

        board.cacheFlMotorPower(flPower);
        board.cacheFrMotorPower(frPower);
        board.cacheBlMotorPower(blPower);
        board.cacheBrMotorPower(brPower);



        telemetry.addData("Front left/Right", "%4.2f, %4.2f", flPower, frPower);
        telemetry.addData("Back  left/Right", "%4.2f, %4.2f", blPower, brPower);
        telemetry.addData("Voltage", board.getCachedVoltage());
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


