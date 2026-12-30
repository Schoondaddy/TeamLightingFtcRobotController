package org.firstinspires.ftc.teamcode.drivercontrol;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.teleop.PIDTuneTeleOp;
import org.firstinspires.ftc.teamcode.utils.LiveGraphServer;

import java.util.ArrayList;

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

        flywheelVel = 2160.0;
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
        board.setFlywheelTPS(flywheelVel);
        board.setAimServoPosition(hoodAngle);
        board.deployBlocker();
        matchTimer = new ElapsedTime();
        errorWindow.clear();
        errorSum = 0.0;
        p = 0.000500;
        i = 0.000005;
        d = 0.0;
        f = 0.000401;
    }

    @Override public void loop() {
        double actualFlywheelVel = board.getFlywheelTPS();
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
            p += .000005;
        }
        if(gamepad1.dpad_down) {
            p-= .000005;
        }
        if (gamepad1.dpad_right) {
            i += .000001;
        }
        if (gamepad1.dpad_left) {
            i -= .000001;
        }
        if (gamepad1.y) {
            d += .0000001;
        }
        if (gamepad1.a) {
            d -= .0000001;
        }
        if (gamepad1.b) {
            f += .0000005;
        }
        if (gamepad1.x) {
            f -= .0000005;
        }
        board.flywheelController.setPIDFCoefficients(new PIDFCoefficients(p,i,d,f));

        if (gamepad1.rightBumperWasPressed()) {
            flywheelStop = !flywheelStop;
            board.setFlywheelTPS(flywheelVel);
        }
        if (!flywheelStop) {
            flywheelVel = handleFWheel();
        } else {
            board.setFlywheelTPS(1000);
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
        telemetry.addData("Actual FW speed: ", board.getFlywheelTPS());
        telemetry.addData("Power: ", board.flywheelController.power);
        telemetry.addData("Past 5 second FW Inaccuracy", aveError);
        telemetry.addData("PID coeffs: ", board.flywheelController.getPIDFCoefficients().toString());
        double currError = actualFlywheelVel - flywheelVel;
        graph.put("objective_error", currError);
        graph.put("percent_error", currError / flywheelVel);
    }

    public double handleFWheel() {
        double increment = 6;
        if (Math.abs(gamepad1.left_stick_y) > .1) {
            flywheelVel += increment * gamepad1.left_stick_y;
            board.setFlywheelTPS(flywheelVel);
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
