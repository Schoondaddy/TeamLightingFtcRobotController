package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import static dev.nextftc.units.Units.Radians;
import static dev.nextftc.units.Units.RadiansPerSecond;

import androidx.annotation.NonNull;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import dev.nextftc.control.filters.SlewRateLimiter;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.Angle;

public class Intake implements Mechanism {
    private final double throttle = 0.7;
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    private final NextMotor motor = new NextMotor("intake_motor", Radians.of(radiansPerTick));
    private boolean inwardToggle = false;
    private double targetPower = 0.0;
    private final SlewRateLimiter limiter = new SlewRateLimiter(8.0);
    public Intake() {
        motor.setDirection(NextMotor.Direction.REVERSE);
        motor.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE);
    }
    @Override
    public void periodic() {
        double fuckassPower = limiter.calculate(targetPower);
        motor.setThrottle(fuckassPower);
    }

    @NonNull
    @Override
    public Command getDefaultCommand() {
        return  Command.build()
                .setExecute(() -> {
                    if (inwardToggle) intake(); else idle();
                })
                .setDone(() -> false)
                .requiring(this);
    }
    public Command idleHold() {
        return hold(this::idle);
    }

    public Command toggleInward() {
        return Commands.instant(() -> inwardToggle = !inwardToggle);
    }
    public Command setInward(Boolean inward) {
        return Commands.instant(() -> inwardToggle = inward);
    }

    public Command intakeHold() {
        return hold(this::intake);
    }

    public Command outtakeHold() {
        return hold(this::outtake);
    }
    private Command hold(Runnable action) {
        return Command.build()
                .setExecute(action)
                .setDone(() -> false)
                .requiring(this);
    }

    private void intake() { targetPower = throttle;}
    private void outtake() { targetPower = -throttle;}
    private void idle() {targetPower = 0.0;}
}
