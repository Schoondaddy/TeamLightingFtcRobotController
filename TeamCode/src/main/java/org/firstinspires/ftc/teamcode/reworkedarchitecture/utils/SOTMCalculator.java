package org.firstinspires.ftc.teamcode.reworkedarchitecture.utils;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;

public class SOTMCalculator {
    public static final class Solution {
        public final double heading, fwTPS,hoodAngle;
        public Solution(double heading, double fwTPS, double hoodAngle) {
            this.heading = heading;
            this.fwTPS = fwTPS;
            this.hoodAngle = hoodAngle;
        }
    }
    public static Solution calculate(Pose position, Velocity velocity, double latency) {
        Pose predPose = new Pose(
                position.x() + (latency * velocity.vx),
                position.y() + (latency * velocity.vy)
        );
        return new Solution(0.0,0.0,0.0); //placeholder
    }
}
