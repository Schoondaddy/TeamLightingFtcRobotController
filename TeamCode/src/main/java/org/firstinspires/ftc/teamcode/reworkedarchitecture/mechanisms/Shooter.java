package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;



import static dev.nextftc.units.Units.Radians;
import static dev.nextftc.units.Units.RadiansPerSecond;

import androidx.annotation.NonNull;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import org.firstinspires.ftc.teamcode.reworkedarchitecture.utils.AdvMath;

import java.util.List;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.AngularVelocity;

public class Shooter implements Mechanism {
    private final double[] fwCoefficients = {1.0, 1.0};
    private final double[] haCoefficients = {1.0, 1.0};
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    public final NextMotor motor1 = new NextMotor("flywheel_motor_1",Radians.of(radiansPerTick));
    public final NextMotor motor2 = new NextMotor("flywheel_motor_2",Radians.of(radiansPerTick));
    private final NextServo servo = new NextServo("aim_servo");
    public Shooter() {
        servo.setPwmRange(500,1300);
        motor2.setDirection(NextMotor.Direction.REVERSE);

        double p = 0.0;
        double i = 0.0;
        double d = 0.0;
        double s = 0.0;
        double a = 0.0;
        double v = 0.0;

        motor1.getVelocityConstants()
                .withP(p)
                .withI(i)
                .withD(d)
                .withS(s)
                .withA(a)
                .withV(v);

        motor2.getVelocityConstants()
                .withP(p)
                .withI(i)
                .withD(d)
                .withS(s)
                .withA(a)
                .withV(v);
    }

    @NonNull
    @Override
    public Command getDefaultCommand() {
        return Command.build()
                .setExecute(() -> {
                    motor1.setThrottle(0.0);
                    motor2.setThrottle(0.0);
                })
                .setDone(() -> false)
                .requiring(this);
    }

    public Command lock(DoubleSupplier dist) {
        double TPS = AdvMath.polyDeg(dist.getAsDouble(), fwCoefficients);
        AngularVelocity setPoint = RadiansPerSecond.of(TPS * radiansPerTick);
        double angle = AdvMath.polyDeg(dist.getAsDouble(), haCoefficients);
        return Commands.instant(() -> {
            motor1.setVelocitySetpoint(setPoint);
            motor2.setVelocitySetpoint(setPoint);
            servo.setPosition(angle);
        }).requiring(this);
    }

    public Command shootSpeed(double speed) {
        return Commands.instant(() -> motor1.setVelocitySetpoint(RadiansPerSecond.of(speed)))
                .with(Commands.instant(() -> motor2.setVelocitySetpoint(RadiansPerSecond.of(speed))));
    }
}
