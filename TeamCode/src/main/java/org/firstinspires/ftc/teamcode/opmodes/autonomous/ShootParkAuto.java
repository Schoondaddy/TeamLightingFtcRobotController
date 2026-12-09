package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.drivercontrol.LM2Control;
import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage;
import org.firstinspires.ftc.teamcode.opmodes.teleop.LM2TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.states.StateCategory;
import org.firstinspires.ftc.teamcode.states.StateMachine;
import org.firstinspires.ftc.teamcode.states.intakepassthrough.IntakePassthroughIdle;

@Autonomous
public class ShootParkAuto extends OpMode {
    private final Pose START_POSITION = new Pose(58.5, 8.5, Math.PI/2);
    private Follower follower;
    private LM2Board board;
    private StateMachine<LM2Board, LM2TeleOp> intakePassthroughStateMachine;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        board = new LM2Board();
        board.init(hardwareMap);
        follower.setPose(START_POSITION);

    }

    @Override
    public void start() {
        return;
    }

    @Override
    public void loop() {
        return;
    }
}
