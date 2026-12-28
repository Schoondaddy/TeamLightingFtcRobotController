package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.commands.Commands;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextRGBIndicator;
import dev.nextftc.robot.Mechanism;

public class IndicatorLight implements Mechanism {
    private NextRGBIndicator indicator = new NextRGBIndicator(RobotController.controlHub(), 0);

    public Command setColor(NextRGBIndicator.Color color) {
        return Commands.instant(() -> indicator.setColor(color));
    }

    public Command setBrightness(double brightness) {
        return Commands.instant(() -> indicator.setBrightness(brightness));
    }
}
