package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import static dev.nextftc.units.Units.Radians;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.units.measuretypes.Angle;

public class Intake implements Mechanism {
    private final double TPS = 1400.0;
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    private final NextMotor motor = new NextMotor("intake_motor", Radians.of(radiansPerTick));
    private boolean defaultOn = false;
    public Intake() {
        motor.getVelocityConstants()
                .withP(0.0)
                .withI(0.0)
                .withD(0.0)
                .withS(0.0)
                .withA(0.0)
                .withV(0.0);
    }


}
