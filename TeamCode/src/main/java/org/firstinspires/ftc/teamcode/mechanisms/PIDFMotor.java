package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

public class PIDFMotor {
    /** Motor should be initialized from hardware map and set to desired direction outside of this class */
    private final DcMotor motor;
    private final VoltageSensor voltageSensor;
    private final ElapsedTime elapsedTime;

    private final double p;
    private final double i;
    private final double d;
    private final double f;

    private double targetTPS;
    /** The current rotation speed of the motor, in ticks per second. */
    private double currentTPS;
    /** The rotation speed of the motor during the previous call of {@link loop() }, in ticks per second. */
    private double previousTPS;
    private int previousPosition;
    private double previousTime;

    public PIDFMotor(DcMotor motor, VoltageSensor voltageSensor, double p, double i, double d, double f) {
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        this.motor = motor;
        this.voltageSensor = voltageSensor;
        this.elapsedTime = new ElapsedTime();

        targetTPS = 0.0;
        previousTPS = 0.0;
        previousPosition = this.motor.getCurrentPosition();
        previousTime = this.elapsedTime.time();

        this.p = p;
        this.i = i;
        this.d = d;
        this.f = f;
    }

    public PIDFMotor(DcMotor motor, VoltageSensor voltageSensor, PIDFCoefficients coefficients) {
        this(motor, voltageSensor, coefficients.p, coefficients.i, coefficients.d, coefficients.f);
    }

    public void loop() {
        int currentPosition = motor.getCurrentPosition();
        double currentTime = elapsedTime.time();

        currentTPS = (currentPosition - previousPosition) / (currentTime - previousTime);
    }

    public void setTargetTPS(double targetTPS) {
        this.targetTPS = targetTPS;
    }
    public double getTargetTPS() {
        return targetTPS;
    }
    public double getCurrentTPS() {
        return currentTPS;
    }

    public void setPIDFCoefficients(PIDFCoefficients coefficients) {
        this.p = coefficients.p;
        this.i = coefficients.i;
        this.d = coefficients.d;
        this.f = coefficients.f;
    }

    public PIDFCoefficients getPIDFCoefficients() {
        return new PIDFCoefficients(p, i, d, f);
    }
}
