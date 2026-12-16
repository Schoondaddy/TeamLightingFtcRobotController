package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;

public class PIDFMotor {
    private final VoltageSensor voltageSensor;

    private final double p;
    private final double i;
    private final double d;
    private final double f;

    private double targetTPS;

    public PIDFMotor(VoltageSensor voltageSensor, PIDFCoefficients coefficients) {
        this.voltageSensor = voltageSensor;
        this.p = coefficients.p;
        this.i = coefficients.i;
        this.d = coefficients.d;
        this.f = coefficients.f;
    }

    public PIDFMotor(VoltageSensor voltageSensor, double p, double i, double d, double f) {
        this.voltageSensor = voltageSensor;
        this.p = p;
        this.i = i;
        this.d = d;
        this.f = f;
    }




}
