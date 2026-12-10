package org.firstinspires.ftc.teamcode.states.tippushblue;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.ShootPushAuto;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

public class ShootState  extends RobotState<LM2Board, ShootPushAuto> {
    private ElapsedTime timer;
    public ShootState() { super(StateCategory.TURRET_AIM); }

    @Override
    public void onStateStart() {
        System.out.println("This state was transitioned into!");
        timer.reset();
        board.cachePassthroughMotorPower(0.70);
        board.setFlywheelMotor1Vel(0.63); // set value
        board.setFlywheelMotor2Vel(0.63); //set values
    }

    @Override
    public void onStateLoop() {
        if (timer.seconds() > 5.0) {
            opMode.shootSM.transitionState(IdleShooterState.class);
            opMode.driveSM.transitionState(ToGardenState.class);
        }
    }

    @Override
    public void onStateEnd() {
        System.out.println("This state was transitioned out of!");
    }
}
