package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.Robot;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.utils.PoseUtils;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

@NextTeleop
public class LM2TeleOp extends NextOpMode {
    public final Robot robot;
    public Drivetrain drivetrain;
    private Follower follower;
    public LM2TeleOp (Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        follower = robot.pedro.follower();
    }
    @Override
    public void start() {
        CommandGamepad driver = new CommandGamepad(gamepad1);

        Command lockCmd = robot.drivetrain.holdPose(() -> PoseUtils.facingClosest(follower.pose(), new Pose(58, 86.5), new Pose(58, 53.5)));
        Command driveCmd = robot.drivetrain.fieldCentricDrive(gamepad1);

        Trigger notLocked = new Trigger(() -> !lockCmd.isScheduled());

        driver.a().toggleOnTrue(lockCmd);
        notLocked.onTrue(driveCmd);

        driver.rightTrigger().isOver(0.5).and(notLocked).onTrue(robot.intake.toggleInward().with(robot.passthrough.toggleInward()));//Intake Passthrough, toggle
        driver.leftBumper().and(notLocked).whileTrue(robot.intake.outtakeHold().with(robot.passthrough.idleHold())); //Intake outwards, Passthrough idle,  hold
        driver.rightBumper().and(notLocked).whileTrue(robot.intake.outtakeHold().with(robot.passthrough.outtakeHold())); // Intake & Passthrough outwards, hold

        //not implemented
        driver.y().and(notLocked).onTrue(Command.build()); //depollinator
    }
}
