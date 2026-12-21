package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;



import static dev.nextftc.units.Units.Radians;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;

public class Shooter implements Mechanism {
    private final double radiansPerTick = (2.0 * Math.PI) / 28.0;
    private NextMotor motor1 = new NextMotor("flywheel_motor_1",Radians.of(radiansPerTick));
    private NextMotor motor2 = new NextMotor("flywheel_motor_2",Radians.of(radiansPerTick));
    private NextServo servo = new NextServo("aim_servo");
    public Shooter() {
        
    }

}
