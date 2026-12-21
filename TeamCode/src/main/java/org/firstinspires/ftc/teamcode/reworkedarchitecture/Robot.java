package org.firstinspires.ftc.teamcode.reworkedarchitecture;

import androidx.annotation.NonNull;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Depollinator;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.IndicatorLight;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Passthrough;
import org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms.Shooter;

import java.util.Set;

import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.v2.pedro.PedroMechanism;

public class Robot implements NextRobot {
    public final PedroMechanism pedro = new PedroMechanism(Constants::create);
    public final Drivetrain drivetrain = new Drivetrain(pedro.follower());
    public final Intake intake = new Intake();
    public final Passthrough passthrough = new Passthrough();
    public final Depollinator depollinator = new Depollinator();
    public final Shooter shooter = new Shooter();
    public final IndicatorLight indicatorLight = new IndicatorLight();
    public Robot () {

    }

    @NonNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(pedro, drivetrain, intake, passthrough, depollinator, shooter, indicatorLight);
    }
}
