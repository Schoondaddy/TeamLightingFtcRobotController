package org.firstinspires.ftc.teamcode.states.tippushblue;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.ShootPushAuto;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

public class ToGardenState  extends RobotState<LM2Board, ShootPushAuto> {
    public ToGardenState() { super(StateCategory.DRIVE); }

    @Override
    public void onStateStart() {
        board.cacheIntakeMotorPower(0.70);
        KoolPaths paths = new KoolPaths();
        schedule(follow(opMode.follower, paths.path1()));

        System.out.println("This state was transitioned into!");
    }

    @Override
    public void onStateLoop() {
        if (!opMode.follower.isBusy()) {
            opMode.driveSM.transitionState(ToPushState.class);
        }
        System.out.println("This state was active during an op-mode loop!");
    }

    @Override
    public void onStateEnd() {
        board.cacheIntakeMotorPower(0.0);
        board.cachePassthroughMotorPower(0.0);
        System.out.println("This state was transitioned out of!");
    }
}
