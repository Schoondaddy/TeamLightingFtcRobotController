package org.firstinspires.ftc.teamcode.states.tippushblue;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.ShootPushAuto;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

public class PushState  extends RobotState<LM2Board, ShootPushAuto> {
    public PushState() { super(StateCategory.DRIVE); }

    @Override
    public void onStateStart() {

        KoolPaths paths = new KoolPaths();
        schedule(follow(opMode.follower, paths.path3()));
    }

    @Override
    public void onStateLoop() {
        System.out.println("This state was active during an op-mode loop!");
    }

    @Override
    public void onStateEnd() {
        System.out.println("This state was transitioned out of!");
    }
}
