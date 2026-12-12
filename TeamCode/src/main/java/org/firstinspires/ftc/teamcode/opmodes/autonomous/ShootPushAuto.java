package org.firstinspires.ftc.teamcode.opmodes.autonomous;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.states.StateCategory;
import org.firstinspires.ftc.teamcode.states.StateMachine;
import org.firstinspires.ftc.teamcode.states.tippushblue.DriveWaitState;
import org.firstinspires.ftc.teamcode.states.tippushblue.ShootState;


    @Autonomous
    public class ShootPushAuto extends OpMode {
        public final boolean allianceFlip = false;
        public Follower follower;
        public PoseFactory p = PoseFactory.degrees();
        /** The hardware the Autonomous uses */
        LM2Board board;
        /** The state machine */
        public StateMachine<LM2Board, ShootPushAuto> driveSM;
        public StateMachine<LM2Board, ShootPushAuto> shootSM;
        /** The time that has elapsed during the match */
        public ElapsedTime matchTimer;
        @Override
        public void init() {
            if (allianceFlip) {
                p = p.mirrorY(70.75);
            }
            Scheduler.reset();
            follower = Constants.create(hardwareMap);
            follower.setPose(new Pose(57.1, 7.8, Math.PI / 2));
            board = new LM2Board();
            board.init(hardwareMap);
            driveSM = new StateMachine<>(this, telemetry, board, gamepad1, gamepad2, StateCategory.DRIVE);
            shootSM = new StateMachine<>(this, telemetry, board, gamepad1, gamepad2, StateCategory.TURRET_AIM);

        }
        @Override
        public void start() {
            driveSM.init(new DriveWaitState());
            shootSM.init(new ShootState());

        }

        @Override
        public void loop() {
            board.readLoop();
            follower.update();
            Scheduler.execute();
            driveSM.loop();
            shootSM.loop();
            board.writeLoop();
        }
        @Override
        public void stop() {
            OpModeStorage.autonomousEndPose = follower.pose();
        }
        }

