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
        timer = new ElapsedTime();
        System.out.println("This state was transitioned into!");
        timer.reset();
        board.setAimServoPosition(0.4);
        board.setFlywheelMotor1Vel(2150.0); // set value
        board.setFlywheelMotor2Vel(2150.0); //set values
    }

    @Override
    public void onStateLoop() {
        if (timer.seconds() > 3.0) {
            board.retractBlocker();
            board.cachePassthroughMotorPower(0.75);
        }
        if (timer.seconds() > 7.0) {
            board.deployBlocker();
            opMode.shootSM.transitionState(IdleShooterState.class);
            opMode.driveSM.transitionState(ToGardenState.class);
        }
    }

    @Override
    public void onStateEnd() {
        System.out.println("This state was transitioned out of!");
    }
}
