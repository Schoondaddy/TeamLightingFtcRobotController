package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import org.firstinspires.ftc.teamcode.reworkedarchitecture.Robot;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

@NextTeleop
public class ShootNShitTeleOp extends NextOpMode {
    private final Robot robot;

    public ShootNShitTeleOp(Robot robot) {
        super(robot, BulkReadHook.INSTANCE);
        this.robot = robot;
    }

    @Override
    public void start() {
        CommandGamepad driver = new CommandGamepad(gamepad1);
        driver.a().onTrue(robot.shooter.shootAtSpeed(2200.0));
        driver.b().onTrue(robot.passthrough.toggleInward().with(robot.intake.toggleInward()));

    }
}
