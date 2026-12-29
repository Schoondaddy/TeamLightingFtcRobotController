package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.ivy.pedro.PedroCommands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.function.Supplier;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.drive.DriveCommands;
import dev.nextftc.v2.pedro.PedroMechanism;

public class Drivetrain implements Mechanism {
    private final NextMotor frontLeft = new NextMotor("fl_motor");
    private final NextMotor frontRight = new NextMotor("fr_motor");
    private final NextMotor backLeft = new NextMotor("bl_motor");
    private final NextMotor backRight = new NextMotor("br_motor");
    private Follower follower;
    public PedroMechanism pedro;
    public Drivetrain() {
        frontLeft.setDirection(NextMotor.Direction.REVERSE);
        backLeft.setDirection(NextMotor.Direction.REVERSE);

    }
    public void configureFollower(PedroMechanism pedro) {
        this.pedro = pedro;
    }
    public Command fieldCentricDrive(Gamepad gamepad) {
        Command rawDrive = DriveCommands.mecanumDriveFieldCentric(
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                gamepad,
                () -> pedro.follower().pose().heading()
        );

        return Commands.instant(pedro.follower()::idle)
                .then(rawDrive)
                .requiring(this);
    }


    /**
     * Supplies a command to hold the current pose
     * @return The hold command.
     */
    public Command holdPose() {
        return holdPose(pedro.follower()::pose);
    }

    /**
     * Supplies a command to hold the inputted pose
     * @param pose the pose the command holds
     * @return The hold command
     */
    public Command holdPose(Pose pose) {
        return holdPose(() -> pose);
    }

    /**
     * Supplies a command to hold a dynamically changing pose
     * @param poseSupplier a supplier that feeds the held pose
     * @return The hold command
     */
    public Command holdPose(Supplier<Pose> poseSupplier) {
        return Command.build()
                .setStart(() -> pedro.follower().hold(poseSupplier.get()))
                .setDone(() -> false)
                .setEnd(endCondition -> pedro.follower().idle())
                .requiring(this);
    }
}
