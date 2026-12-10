package org.firstinspires.ftc.teamcode.states.tippushblue;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.ShootPushAuto;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

public class IdleShooterState  extends RobotState<LM2Board, ShootPushAuto> {
    public IdleShooterState() { super(StateCategory.TURRET_AIM); }

    @Override
    public void onStateStart() {
        System.out.println("This state was transitioned into!");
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
