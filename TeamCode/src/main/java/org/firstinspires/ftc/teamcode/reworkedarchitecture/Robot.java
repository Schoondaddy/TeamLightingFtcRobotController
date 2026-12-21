package org.firstinspires.ftc.teamcode.reworkedarchitecture;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Depollinator;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Passthrough;

import java.util.Set;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.v2.pedro.PedroMechanism;

public class Robot implements NextRobot {
    public final PedroMechanism pedro = new PedroMechanism(Constants::create);
    public final Drivetrain drivetrain = new Drivetrain(pedro.follower());
    public final Intake intake = new Intake();
    public final Passthrough passthrough = new Passthrough();
    public final Depollinator depollinator = new Depollinator();
    public Robot () {

    }

    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(pedro, drivetrain, intake, passthrough, depollinator);
    }
}
