package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;

@Autonomous
public class TwoHeftyThrobbingTipsAuto extends OpMode {
    LM2Board board;

    Command shoot = sequential(
            instant(() -> {
                board.setAimServoPosition(0.4);
                board.setFlywheelTPS(2150.0);
            }),
            waitMs(3000),
            instant(() -> {
                board.retractBlocker();
                board.cachePassthroughMotorPower(0.75);
            }),
            waitMs(4000)
    );

    @Override
    public void init() {
        board = new LM2Board();
        board.init(hardwareMap);
    }

    @Override
    public void start() {
        schedule(shoot);
    }
    @Override
    public void loop() {
    }
}
