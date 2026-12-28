package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

public class PIDFController {
    /** Motors should be initialized from hardware map and set to desired direction outside of this class */
    private final DcMotor[] motors;
    private final VoltageSensor voltageSensor;
    private final double NOMINAL_VOLTAGE = 12.0;
    private final ElapsedTime elapsedTime;

    private final double EMA_ALPHA = 0.5;

    private double kP;
    private double kI;
    private double kD;
    private double kF;

    private double targetTPS;

    /** The position read by the motor encoders during the previous call of {@link loop() }
     *  Used to find motor position differentials for TPS calculations. */
    private int[] previousPositions;
    /** The time value held by {@link elapsedTime} during the previous call of {@link loop() }
     *  Used to find time differential for TPS calculation. */
    private double previousTime;
    /** The rotation speed of the motors, in ticks per second, during the previous call of {@link loop() }.
     *  Found by taking the average TPS across all motors in the system.
     *  Used to find TPS differential for derivative calculation. */
    private double previousTPS;
    /** The error of the current calculated TPS from the target TPS value, in ticks per second, during the previous call of {@link loop() }.
     *  Used to estimate average error between the current and previous calls of {@link loop() } for error integral summation. */
    private double previousError;
    /** The time-weighted sum of errors over all previous calls of {@link loop() }. */
    private double integral;

    public double power;

    public PIDFController(DcMotor[] motors, VoltageSensor voltageSensor, double p, double i, double d, double f) {
        previousPositions = new int[motors.length];
        for (int j = 0; j < motors.length; j++) {
            motors[j].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motors[j].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            previousPositions[j] = motors[j].getCurrentPosition();
        }
        this.motors = motors;
        this.voltageSensor = voltageSensor;
        this.elapsedTime = new ElapsedTime();

        targetTPS = 0.0;
        previousTPS = 0.0;
        previousTime = this.elapsedTime.time();
        integral = 0.0;

        this.kP = p;
        this.kI = i;
        this.kD = d;
        this.kF = f;
    }

    public PIDFController(DcMotor motors[], VoltageSensor voltageSensor, PIDFCoefficients coefficients) {
        this(motors, voltageSensor, coefficients.p, coefficients.i, coefficients.d, coefficients.f);
    }

    public void loop() {
        /** The current rotation speed of the motor, in ticks per second. */
        double currentTPS = 0.0;
        double currentTime = elapsedTime.time();
        int[] currentPositions = new int[motors.length];
        for (int j = 0; j < motors.length; j++) {
            currentPositions[j] = motors[j].getCurrentPosition();
            currentTPS += (currentPositions[j] - previousPositions[j]) / (currentTime - previousTime);
        }
        currentTPS /= motors.length;



        double error = targetTPS - currentTPS;
        integral += (error + previousError)/2 * (currentTime - previousTime);
        double derivative = (currentTPS - previousTPS) / (currentTime - previousTime);

        power = kP * error + kI * integral + kD * derivative + kF * targetTPS;
        power = clampPower(applyVoltageCompensation(power));
        for (DcMotor motor : motors) {
            motor.setPower(power);
        }

        previousPositions = currentPositions;
        previousTime = currentTime;
        previousTPS = currentTPS * EMA_ALPHA + previousTPS * (1 - EMA_ALPHA);
        previousError = error;
    }

    /** Applies voltage compensation. Voltage rounded to nearest 10th. */
    private double applyVoltageCompensation(double power) {
        double voltage = (int) (voltageSensor.getVoltage() * 10 + 0.5) / 10.0;
        return power * NOMINAL_VOLTAGE / voltage;
    }
    /** Clamps input power between 0.0 and 1.0 */
    private double clampPower(double power) {
        if (power >= 1.0) {
            return 1.0;
        } else return Math.max(power, 0.0);
    }

    public void setTargetTPS(double targetTPS) {
        this.targetTPS = targetTPS;
    }
    public double getTargetTPS() {
        return targetTPS;
    }
    public double getCurrentTPS() {
        return previousTPS;
    }

    public void setPIDFCoefficients(PIDFCoefficients coefficients) {
        this.kP = coefficients.p;
        this.kI = coefficients.i;
        this.kD = coefficients.d;
        this.kF = coefficients.f;
    }

    public PIDFCoefficients getPIDFCoefficients() {
        return new PIDFCoefficients(kP, kI, kD, kF);
    }
}
