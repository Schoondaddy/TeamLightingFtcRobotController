package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import org.firstinspires.ftc.teamcode.reworkedarchitecture.Robot;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop
public class PIDTuneTeleOpCool extends NextOpMode {
    private final Robot robot;

    public PIDTuneTeleOpCool(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }
    @Override
    public void start() {
        CommandGamepad gp = new CommandGamepad(gamepad1);

        gp.x().whileTrue(robot.passthrough.intakeHold());
        gp.y().whileTrue(robot.passthrough.outtakeHold());
        gp.a().whileTrue(robot.intake.intakeHold());
        gp.b().whileTrue(robot.intake.outtakeHold());

        gp.rightTrigger().isOver(.5)
                .whileTrue(robot.passthrough.intakeHold().with(robot.intake.intakeHold()));
        gp.leftTrigger().isOver(.5)
                .whileTrue(robot.passthrough.outtakeHold().with(robot.intake.outtakeHold()));

        gp.rightBumper().whileTrue(robot.shooter.shootAtSpeed(2200.0));

    }

    @Override
    public void periodic() {
        telemetry.addData("RPM: ", robot.shooter.leadMotor.getEncoderVelocity());
    }


}
