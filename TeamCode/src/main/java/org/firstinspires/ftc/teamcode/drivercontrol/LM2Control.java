package org.firstinspires.ftc.teamcode.drivercontrol;

import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.applyDeadzone;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.multiAbsMax;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.quadraticScale;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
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
    private double angleToTarget;
    private Follower follower;
    private boolean shootingLock;
    private ElapsedTime killSwitchTimer;
    private final PoseFactory q2 = PoseFactory.degrees();
    private final PoseFactory q1 = q2.mirrorX(72.0);
    private final PoseFactory q3 = q2.mirrorY(72.0);
    private final PoseFactory q4 = q3.mirrorX(72.0);

    private final Pose quad2Start = q2.of(8.8, 132.7, 0);
    private final Pose quad1Start = q1.of(8.8, 132.7, 0);
    private final Pose quad3Start = q3.of(8.8, 132.7, 0);
    private final Pose quad4Start = q4.of(8.8, 132.7, 0);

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
        if (currentPose.y() > 72.0) {
            targetPose = aimPoints[0];
        } else {
            targetPose = aimPoints[1];
        }

        telemetry.addData("X: ", targetPose.x());
        telemetry.addData("Y: ", targetPose.y());

        //kill switch - now odo reset
        if (gamepad2.touchpadWasPressed()) {
            killSwitchTimer.reset();
        }
        if (gamepad2.touchpad) {
            gamepad2.rumbleBlips(3);
            if (killSwitchTimer.seconds() > killSwitchHoldTime) {
                Pose quadrant;
                if (currentPose.y() > 72.0) {
                    if (currentPose.x() > 72.0) {
                        quadrant = quad1Start:
                    } else {
                        quadrant = quad2Start;
                    }
                } else {
                    if (currentPose.x() > 72.0) {
                        quadrant = quad4Start;
                    } else {
                        quadrant = quad3Start;
                    }
                }
                double halfPi = Math.PI / 2.0;
                double nearestCardinal = Math.round(currentPose.heading() / halfPi ) * halfPi;
                nearestCardinal = (nearestCardinal % (2 * Math.PI) + (2 * Math.PI)) % (2 * Math.PI);
                opMode.follower.setPose(new Pose(quadrant.x(), quadrant.y(), nearestCardinal);
                gamepad1.rumbleBlips(3);
                gamepad2.rumbleBlips(3);
            }
        }
        /*
        if (killSwitch) {
            return;
        }
        */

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
    private void lockedDCLogic() {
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
        if (gamepad1.aWasPressed() || Math.abs(gamepad1.left_stick_x) > 0.8 || Math.abs(gamepad1.left_stick_y) > 0.8) {
            board.deployBlocker();
            opMode.intakePassthroughStateMachine.transitionState(IntakePassthroughForward.class);
            angleToTarget = 0.0;
            shootingLock = false;
            validShot = false;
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
            board.cacheFlMotorPower(0.0);
            board.cacheFrMotorPower(0.0);
            board.cacheBlMotorPower(0.0);
            board.cacheBrMotorPower(0.0);

            angleToTarget = Math.atan2(targetPose.y() - currentPose.y(), targetPose.x() - currentPose.x());
            shootingLock = true;
            validShot = false;
            follower.hold(new Pose(currentPose.x(), currentPose.y(), angleToTarget));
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
        double axial;
        double lateral;
        double yaw;
        axial = -quadraticScale(applyDeadzone(gamepad1.left_stick_y, 0.05));
        lateral = quadraticScale(applyDeadzone(gamepad1.left_stick_x, 0.05));
        yaw = quadraticScale(applyDeadzone(gamepad1.right_stick_x, 0.05));

        if (fieldCentric) {
            double theta = -follower.pose().heading();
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


