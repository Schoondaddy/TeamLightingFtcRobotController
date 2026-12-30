package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.reworkedarchitecture.Robot;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop
public class PIDTuneTeleOp extends NextOpMode {
    private final Robot robot;

    public PIDTuneTeleOp(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }
    @Override
    public void start() {
        CommandGamepad gp = new CommandGamepad(gamepad1);

        gp.x().onTrue(robot.passthrough.intakeHold());
        gp.y().onTrue(robot.passthrough.outtakeHold());
        gp.a().onTrue(robot.intake.intakeHold());
        gp.b().onTrue(robot.intake.outtakeHold());

        gp.rightTrigger().isOver(.5)
                .onTrue(robot.passthrough.intakeHold().with(robot.intake.intakeHold()));
        gp.leftTrigger().isOver(.5)
                .onTrue(robot.passthrough.outtakeHold().with(robot.intake.outtakeHold()));

        gp.rightBumper().onTrue(robot.shooter.shootAtSpeed(2200.0));

    }

}
