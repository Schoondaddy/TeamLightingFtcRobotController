package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import static dev.nextftc.units.Units.Radians;
import static dev.nextftc.units.Units.RadiansPerSecond;

import androidx.annotation.NonNull;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.Angle;
import dev.nextftc.units.measuretypes.AngularVelocity;

public class Passthrough implements Mechanism {
    private final double TPS = 1400.0;
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    private final NextMotor motor = new NextMotor("passthrough_motor", Radians.of(radiansPerTick));
    private final AngularVelocity zero = RadiansPerSecond.of(0.0); //to not calculate it every time
    private boolean inwardToggle = false;
    public Passthrough() {
        motor.setDirection(NextMotor.Direction.REVERSE);

        motor.getVelocityConstants()
                .withP(0.002)
                .withI(0.0)
                .withD(0.0)
                .withS(0.08)
                .withA(0.0)
                .withV(0.0015);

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

    private void intake() { motor.setVelocitySetpoint(RadiansPerSecond.of(TPS * radiansPerTick));}
    private void outtake() {motor.setVelocitySetpoint(RadiansPerSecond.of(-1 * TPS * radiansPerTick));}
    private void idle() {motor.setVelocitySetpoint(zero);}
}
