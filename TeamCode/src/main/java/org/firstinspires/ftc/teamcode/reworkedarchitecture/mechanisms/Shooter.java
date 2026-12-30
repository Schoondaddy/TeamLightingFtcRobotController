package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;



import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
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
    public final NextMotor leadMotor = new NextMotor("flywheel_motor_1",Radians.of(radiansPerTick));
    public final NextMotor followerMotor = new NextMotor("flywheel_motor_2",Radians.of(radiansPerTick));
    private final NextServo aimServo = new NextServo("aim_servo");
    private final NextServo blockerServo = new NextServo("blocker_servo");
    public Shooter() {
        aimServo.setPwmRange(500,1300);
        blockerServo.setPwmRange(1600, 2100);
        followerMotor.setDirection(NextMotor.Direction.REVERSE);
        followerMotor.follow(leadMotor);
        leadMotor.getVelocityConstants()
                .withP(0.0)
                .withI(0.0)
                .withD(0.0)
                .withS(0.0)
                .withA(0.0)
                .withV(0.0);
    }

    @NonNull
    @Override
    public Command getDefaultCommand() {
        return Command.build()
                .setExecute(() -> {
                    leadMotor.setThrottle(0.0);
                    blockerServo.setPosition(1.0);
                })
                .setDone(() -> false)
                .requiring(this);
    }

    public Command lock(DoubleSupplier dist) {
        double TPS = AdvMath.polyDeg(dist.getAsDouble(), fwCoefficients);
        AngularVelocity setPoint = RadiansPerSecond.of(TPS * radiansPerTick);
        double angle = AdvMath.polyDeg(dist.getAsDouble(), haCoefficients);
        return Commands.instant(() -> {
            leadMotor.setVelocitySetpoint(setPoint);
            aimServo.setPosition(angle);
            blockerServo.setPosition(0.0);
        }).requiring(this);
    }

    public Command shootAtSpeed(double speed) {
        return Command.build()
                .setStart(() -> {
                    blockerServo.setPosition(0.0);
                    leadMotor.setVelocitySetpoint(RadiansPerSecond.of(speed));
                })
                .setDone(() -> false);
    }

    public Command shootAtSpeedAngle(double speed, double angle) {
        return Command.build()
                .setStart(() -> {
                    blockerServo.setPosition(0.0);
                    leadMotor.setVelocitySetpoint(RadiansPerSecond.of(speed));
                    aimServo.setPosition(angle);
                })
                .setDone(() -> false);
    }
    public Command advShoot(double speed, double angle, double duration) {
        Command setShot = infinite(() -> {
            blockerServo.setPosition(0.0);
            leadMotor.setVelocitySetpoint(RadiansPerSecond.of(speed));
            aimServo.setPosition(angle);
        });

        return deadline(
                waitMs(duration),
                setShot
        ).requiring(this);
    }

    public Command waitShoot(double speed, double angle, double wait, double duration) {
        Command initShot = instant(() -> {
            leadMotor.setVelocitySetpoint(RadiansPerSecond.of(speed));
            aimServo.setPosition(angle);
        });
        return sequential(
               initShot,
                waitMs(wait),
                instant(() -> blockerServo.setPosition(0.0)),
                waitMs(duration)
        );
    }
}
