package org.firstinspires.ftc.teamcode.mechanisms;

import static java.lang.Math.abs;

import android.sax.StartElementListener;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.sun.source.doctree.StartElementTree;

public class LerpMotor {
    private final double POWER_STEP_FACTOR;
    private final double POWER_SNAP_THRESHOLD;

    private final DcMotor motor;
    private double targetPower;
    private double currentPower;

    public LerpMotor(DcMotor motor, double POWER_STEP_FACTOR, double POWER_SNAP_THRESHOLD) {
        this.motor = motor;
        this.POWER_STEP_FACTOR = POWER_STEP_FACTOR;
        this.POWER_SNAP_THRESHOLD = POWER_SNAP_THRESHOLD;
        this.targetPower = 0.0;
        this.currentPower = 0.0;
    }

    public void loop() {
        if (currentPower != targetPower) {
            if (abs(currentPower - targetPower) < POWER_SNAP_THRESHOLD) {
                currentPower = targetPower;
            } else {
                currentPower = lerpPower(currentPower, targetPower, POWER_STEP_FACTOR);
            }
        }

        motor.setPower(currentPower);
    }

    public void setTargetPower(double power) {
        this.targetPower = power;
    }

    public double getTargetPower() {
        return targetPower;
    }

    public void setCurrentPower(double power) {
        this.targetPower = power;
        this.currentPower = power;
    }

    public double getCurrentPower() {
        return currentPower;
    }

    public void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        motor.setZeroPowerBehavior(behavior);
    }

    public void setDirection(DcMotorSimple.Direction direction) {
        motor.setDirection(direction);
    }

    /** Power lerp smoothing */
    private double lerpPower(double current, double target, double stepFactor) {
        return current + (target - current) * stepFactor;
    }
}
