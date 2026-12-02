package org.firstinspires.ftc.teamcode.drivercontrol;

import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.applyDeadzone;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.multiAbsMax;
import static org.firstinspires.ftc.teamcode.drivercontrol.ControlUtils.quadraticScale;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.PIDTuneTeleOp;
import org.firstinspires.ftc.teamcode.opmodes.teleop.TuneTeleOp;
import org.firstinspires.ftc.teamcode.utils.LiveGraphServer;

import java.util.ArrayList;
import java.util.HashMap;

public class PIDTuneControl extends DriverControl<LM2Board, PIDTuneTeleOp>{
    LiveGraphServer graph;
    private ElapsedTime matchTimer;
    ArrayList<Double> xList = new ArrayList<>();
    ArrayList<Double> yList = new ArrayList<>();
    private boolean flywheelStop;
    private double p;
    private double i;
    private double d;
    private double f;
    private boolean driveStop;
    private boolean intakeStop;
    private boolean FWStop;
    private boolean hoodStop;
    private double flywheelVel;
    private double hoodAngle;
    private static class ErrorSample {
        final double time;
        final double error;
        ErrorSample(double time, double error) {
            this.time = time;
            this.error = error;
        }
    }
    private final Deque<ErrorSample> errorWindow = new ArrayDeque<>();
    private double errorSum = 0.0;
    private static final double WINDOW_SECONDS = 5.0;

    public void init(Telemetry telemetry, LM2Board board, PIDTuneTeleOp opMode, Gamepad gamepad1, Gamepad gamepad2) {
        flywheelStop = false;
        this.board = board;
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
        this.telemetry = telemetry;

        this.driveStop = false;
        this.intakeStop = false;
        this.FWStop = false;
        this.hoodStop = false;

        flywheelVel = 2300.0;
        hoodAngle = 0.5;
    }

    @Override
    public void start () {
        graph = new LiveGraphServer(8085);
        try {
            graph.start();
        } catch (IOException e) {
            telemetry.addData("Graph server failed", e.getMessage());
            telemetry.update();
        }
        board.setFlywheelMotor1Vel(flywheelVel);
        board.setFlywheelMotor2Vel(flywheelVel);
        board.setAimServoPosition(hoodAngle);
        board.deployBlocker();
        matchTimer = new ElapsedTime();
        errorWindow.clear();
        errorSum = 0.0;
        p = 3.4;
        i = 0;
        d = 0;
        f = 12.4;
    }

    @Override public void loop() {
        double actualFlywheelVel = ( board.getFlywheelMotor1Vel() + board.getFlywheelMotor2Vel() )/ 2;
        double now = matchTimer.seconds();
        // Use Math.abs(flywheelVel - actualFlywheelVel) if you don't want +/- errors to cancel out
        double currentError = Math.abs(flywheelVel - actualFlywheelVel);

        errorWindow.addLast(new ErrorSample(now, currentError));
        errorSum += currentError;

        while (!errorWindow.isEmpty() && (now - errorWindow.peekFirst().time > WINDOW_SECONDS)) {
            errorSum -= errorWindow.removeFirst().error;
        }

        double aveError = errorWindow.isEmpty() ? 0.0 : errorSum / errorWindow.size();


        if(gamepad1.leftTriggerWasPressed()) {
            board.cacheIntakeMotorPower(0.75);
            board.cachePassthroughMotorPower(0.75);
        } else if (gamepad1.leftTriggerWasReleased()) {
            board.cacheIntakeMotorPower(0.0);
            board.cachePassthroughMotorPower(0.0);
        }

        if (gamepad1.dpad_up) {
            p += .05;
        }
        if(gamepad1.dpad_down) {
            p-= .05;
        }
        if (gamepad1.dpad_right) {
            //i += .001;
        }
        if (gamepad1.dpad_left) {
            //i -= .001;
        }
        if (gamepad1.y) {
            d += .005;
        }
        if (gamepad1.a) {
            d -= .005;
        }
        if (gamepad1.b) {
            f += .05;
        }
        if (gamepad1.x) {
            f -= .05;
        }
        board.flywheelMotor1.setVelocityPIDFCoefficients(p,i,d,f);
        board.flywheelMotor2.setVelocityPIDFCoefficients(p,i,d,f);

        if (gamepad1.rightBumperWasPressed()) {
            flywheelStop = !flywheelStop;
            board.setFlywheelMotor1Vel(flywheelVel);
            board.setFlywheelMotor2Vel(flywheelVel);
        }
        if (!flywheelStop) {
            flywheelVel = handleFWheel();
        } else {
            board.setFlywheelMotor1Vel(1000);
            board.setFlywheelMotor2Vel(1000);
        }

        hoodAngle = handleHood();

        if (gamepad1.rightTriggerWasPressed()) {
            board.retractBlocker();
            board.cachePassthroughMotorPower(0.75);
        } else if (gamepad1.rightTriggerWasReleased()) {
            board.deployBlocker();
            board.cachePassthroughMotorPower(0);
        }
        telemetry.addData("Hood Angle", hoodAngle);
        telemetry.addData("Target FW speed", flywheelVel);
        telemetry.addData("Actual FW speed: ", board.getFlywheelMotor1Vel());
        telemetry.addData("Past 5 second FW Inaccuracy", aveError);
        telemetry.addData("PID coeffs: ", board.flywheelMotor1.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).toString());
        double currError = actualFlywheelVel - flywheelVel;
        graph.put("objective_error", currError);
        graph.put("percent_error", currError / flywheelVel);
    }

    public double handleFWheel() {
        double increment = 6;
        if (Math.abs(gamepad1.left_stick_y) > .1) {
            flywheelVel += increment * gamepad1.left_stick_y;
            board.setFlywheelMotor1Vel(flywheelVel);
            board.setFlywheelMotor2Vel(flywheelVel);
        }
        return flywheelVel;
    }

    public  double handleHood() {
        double increment = 0.005;
        if (Math.abs(gamepad1.right_stick_y) > 0.1) {;
            hoodAngle += increment * gamepad1.right_stick_x;
            if (hoodAngle > 0.0) {
                board.setAimServoPosition(hoodAngle);
            } else {
                hoodAngle -= increment;
            }
        }
        return hoodAngle;
    }

    public void stop() {
        graph.stop();
    }
}
