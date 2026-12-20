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

    public Follower follower;
    public Drivetrain drivetrain;
    public LM2TeleOp (Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
        follower = Constants.create(hardwareMap);
        drivetrain = new Drivetrain(follower );
    }
    @Override
    public void start() {
        CommandGamepad driver = new CommandGamepad(gamepad1);

        Command lockCmd = robot.drivetrain.holdPose(() -> PoseUtils.facingClosest(follower.pose(), new Pose(58, 86.5), new Pose(58, 53.5)));
        Command driveCmd = robot.drivetrain.fieldCentricDrive(gamepad1);

        Trigger notLocked = new Trigger(() -> !lockCmd.isScheduled());

        driver.a().toggleOnTrue(lockCmd);
        notLocked.onTrue(driveCmd);

        driver.a().onTrue(Command.build());
        //not implemented
        driver.y().and(notLocked).onTrue(Command.build()); //depollinator
        driver.rightTrigger().isOver(0.5).and(notLocked).toggleOnTrue(Command.build());//Intake Passthrough, toggle
        driver.leftBumper().and(notLocked).whileTrue(Command.build()); //Intake outwards, Passthrough idle,  hold
        driver.rightBumper().and(notLocked).whileTrue(Command.build()); // Intakke & Passthrough outwards, hold


    }
}
