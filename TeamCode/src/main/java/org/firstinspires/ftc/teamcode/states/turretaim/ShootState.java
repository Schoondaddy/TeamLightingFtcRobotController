package org.firstinspires.ftc.teamcode.states.turretaim;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.LM2Board;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.ShootLeaveAuto;
import org.firstinspires.ftc.teamcode.states.RobotState;
import org.firstinspires.ftc.teamcode.states.StateCategory;

public class ShootState extends RobotState<LM2Board, ShootLeaveAuto> {
    public ShootState() { super(StateCategory.TURRET_AIM); }
    public ElapsedTime stateTimer;
    @Override
    public void onStateStart() {
        stateTimer = new ElapsedTime();
        stateTimer.reset();
        board.setFlywheelMotor2Vel(2150.0);
        board.setFlywheelMotor1Vel(2150.0);
        board.setAimServoPosition(0.4);
    }

    @Override
    public void onStateLoop() {
        if (stateTimer.seconds() > 3.0) {
            if (stateTimer.seconds() < 10.0){
                board.retractBlocker();
                board.cachePassthroughMotorPower(1);
                board.cacheIntakeMotorPower(0.75);
            } else {
                board.deployBlocker();
                board.cachePassthroughMotorPower(0.0);
                board.cacheIntakeMotorPower(0.0);
                board.setFlywheelMotor2Vel(0.0);
                board.setFlywheelMotor1Vel(0.0);
            }

        }

    }

    @Override
    public void onStateEnd() {
    }
}
