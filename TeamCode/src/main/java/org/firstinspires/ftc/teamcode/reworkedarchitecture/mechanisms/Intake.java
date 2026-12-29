package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import static dev.nextftc.units.Units.Radians;
import static dev.nextftc.units.Units.RadiansPerSecond;

import androidx.annotation.NonNull;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.Angle;

public class Intake implements Mechanism {
    private final double throttle = 0.7;
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    private final NextMotor motor = new NextMotor("intake_motor", Radians.of(radiansPerTick));
    private boolean inwardToggle = false;
    public Intake() {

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

    private void intake() { motor.setThrottle(throttle);}
    private void outtake() {motor.setThrottle(-throttle);}
    private void idle() {motor.setThrottle(0.0);}
}
