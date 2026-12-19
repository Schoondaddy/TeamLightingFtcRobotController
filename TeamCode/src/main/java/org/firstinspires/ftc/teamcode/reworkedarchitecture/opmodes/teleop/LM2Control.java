package org.firstinspires.ftc.teamcode.reworkedarchitecture.opmodes.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.pedro.PedroCommands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.utils.PoseUtils;

import dev.nextftc.robot.drive.DriveCommands;
import dev.nextftc.robot.triggers.CommandGamepad;


public class LM2Control extends OpMode {
    private Trigger notHolding;
    public Follower follower;
    public Drivetrain drivetrain;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        drivetrain = new Drivetrain(follower,gamepad1 );
    }
    @Override
    public void start() {
        CommandGamepad driver = new CommandGamepad(gamepad1);
        notHolding = new Trigger(() -> !drivetrain.isHolding());

        driver.a().toggleOnTrue(
                drivetrain.holdPose(() -> PoseUtils.facingClosest(follower.pose(), new Pose(58, 86.5), new Pose(58, 53.5)))
        );

        //intake control and depollinator must be via whenNotHolding
    }

    @Override
    public void loop() {

    }

    private Trigger whenNotHolding(Trigger button) {
        return button.and(notHolding);
    }
}
