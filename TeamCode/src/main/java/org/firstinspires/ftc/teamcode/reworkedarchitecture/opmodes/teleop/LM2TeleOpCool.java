package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.reworkedarchitecture.Robot;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.utils.PoseUtils;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

@NextTeleop
public class LM2TeleOpCool extends NextOpMode {
    private Pose[] hives = {new Pose(58, 86.5), new Pose(58, 53.5)};
    public final Robot robot;
    private Follower follower;
    public LM2TeleOpCool(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }

    @Override
    public void start() {
        follower = robot.pedro.follower();

        robot.drivetrain.configureFollower(robot.pedro.follower());

        Command fakeCommand = Commands.instant(() -> telemetry.addData("a", 1));
        fakeCommand.schedule();
        robot.drivetrain.fieldCentricDrive(gamepad1).schedule();


        CommandGamepad driver = new CommandGamepad(gamepad1);

        Command lockCmd = robot.drivetrain
                .holdPose(() -> PoseUtils.facingClosest(follower.pose(), hives))
                .with(robot.depollinator.retractHold())
                .with(robot.shooter.lock(() -> PoseUtils.closestPoseDistance(follower.pose(), hives)))
                .with(Commands.instant(() -> telemetry.addData("drivin now", false)));
        Command driveCmd = robot.drivetrain.fieldCentricDrive(gamepad1);

        Trigger notLocked = new Trigger(() -> !lockCmd.isScheduled());

        Command depollCmd = robot.depollinator.deploy()
                .with(robot.intake.setInward(true))
                .with(robot.passthrough.setInward(true));

        Command lockTelemetry = Command.build().setExecute(() -> telemetry.addData("Locked", !lockCmd.isScheduled()));
        lockTelemetry.schedule();

        //drivetrain & lock
        driver.a().toggleOnTrue(lockCmd); //Lock
        notLocked.onTrue(driveCmd); //Drive when not locked


        driver.y().and(notLocked).toggleOnTrue(depollCmd); //Depollinator toggle

        //intake commands


        driver.rightTrigger().isOver(0.5).and(notLocked)
                .onTrue(robot.intake.toggleInward()
                .with(robot.passthrough.toggleInward()));//Intake Passthrough, toggle
        driver.leftBumper().and(notLocked)
                .whileTrue(robot.intake.outtakeHold()
                .with(robot.passthrough.idleHold())); //Intake outwards, Passthrough idle,  hold
        driver.rightBumper().and(notLocked)
                .whileTrue(robot.intake.outtakeHold()
                .with(robot.passthrough.outtakeHold())); // Intake & Passthrough outwards, hold


    }
}
