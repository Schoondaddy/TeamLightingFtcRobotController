package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import androidx.annotation.NonNull;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.ivy.pedro.PedroCommands;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.function.Supplier;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.drive.DriveCommands;

public class Drivetrain implements Mechanism {
    private final Command defaultDriveCommand = fieldCentricDrive();

    public final NextMotor frontLeft = new NextMotor("fl_motor");
    public final NextMotor frontRight = new NextMotor("fr_motor");
    public final NextMotor backLeft = new NextMotor("bl_motor");
    public final NextMotor backRight = new NextMotor("br_motor");
    private final Follower follower;
    private final Gamepad gamepad;
    public Drivetrain(Follower follower, Gamepad gamepad) {
        this.follower = follower;
        this.gamepad = gamepad;
        frontLeft.setDirection(NextMotor.Direction.REVERSE);
        backLeft.setDirection(NextMotor.Direction.REVERSE);
    }
    @NonNull
    @Override
    public Command getDefaultCommand() {
        return defaultDriveCommand();
    }

    public Command fieldCentricDrive() {
        Command rawDrive = DriveCommands.mecanumDriveFieldCentric(
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                gamepad,
                () -> follower.pose().heading()
        );

        return Commands.instant(follower::idle)
                .then(rawDrive)
                .requiring(this);
    }

    /**
     * Supplies a command to hold the current pose
     * @return The hold command.
     */
    public Command holdPose() {
        return holdPose(follower::pose);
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
                .setStart(() -> follower.hold(poseSupplier.get()))
                .setDone(() -> false)
                .setEnd(endCondition ->follower.idle())
                .requiring(this);
    }

    public boolean isHolding() {
        return getCurrentCommand() != null && getCurrentCommand() != getDefaultCommand();
    }
}
