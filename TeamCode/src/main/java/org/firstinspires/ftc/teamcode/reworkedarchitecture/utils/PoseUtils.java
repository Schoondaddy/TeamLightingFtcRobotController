package org.firstinspires.ftc.teamcode.reworkedarchitecture.utils;

import com.pedropathing.math.Pose;

public class PoseUtils {
    public static Pose facing(Pose current, Pose target) {
        double heading = Math.atan2(
                target.y() - current.y(),
                target.x() - current.x()
        );
        return new Pose(current.x(), current.y(), heading);
    }

    public static Pose facing(Pose current, double targetX, double targetY) {
        double heading = Math.atan2(
                targetY - current.y(),
                targetX - current.x()
        );
        return new Pose(current.x(), current.y(), heading);
    }
    public static Pose closestPose(Pose current, Pose... targets) {
        if (targets == null || targets.length == 0) {
            return current;
        }

        Pose closest = targets[0];
        double minDistance = current.distance(closest);

        for (int i = 1; i < targets.length; i++) {
            double dist = current.distance(targets[i]);
            if (dist < minDistance) {
                minDistance = dist;
                closest = targets[i];
            }
        }

        return closest;
    }
    public static double closestPoseDistance(Pose current, Pose... targets) {
        if (targets == null || targets.length == 0) {
            return 0.0;
        }

        double minDistance = current.distance(targets[0]);

        for (int i = 1; i < targets.length; i++) {
            double dist = current.distance(targets[i]);
            if (dist < minDistance) {
                minDistance = dist;
            }
        }

        return minDistance;
    }
    public static Pose facingClosest(Pose current, Pose... targets) {
        return facing(current, closestPose(current, targets));
    }
}