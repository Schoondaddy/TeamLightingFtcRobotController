package org.firstinspires.ftc.teamcode.fuckifiknow;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
public class PointFiveThatShitTeleOp extends OpMode {
    @Override
    public void init() {
    }
    @Override
    public void start() {
        Servo servo = hardwareMap.get(Servo.class, "turret_servo_1");
        Servo servo2 = hardwareMap.get(Servo.class, "turret_servo_2");
        Servo servo3 = hardwareMap.get(Servo.class, "turret_servo_3");

        servo.setPosition(0.5);
        servo2.setPosition(0.5);
        servo3.setPosition(0.5);
    }
    @Override
    public void loop() {

    }
}
