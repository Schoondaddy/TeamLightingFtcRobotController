package org.firstinspires.ftc.teamcode.states.tippushblue;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class KoolPaths {
//default red
    private  PoseFactory poseFactory = PoseFactory.degrees();

    private  Pose start = poseFactory.of(57.0573, 7.8238, 180);
    private  Pose path1 = poseFactory.of(8.8, 8.8, 180);
    private  Pose point2 = poseFactory.of(8.8, 67, 270);
    private  Pose point2Control1 = poseFactory.of(45.9835, 62.0698, 0);
    private  Pose point2Segment1Start = poseFactory.of(8.8, 67, 180);
    private  Pose point2Segment1End = poseFactory.of(8.8, 67, 180);
    private  Pose point2Segment3Start = poseFactory.of(8.8, 67, 270);
    private  Pose point2Segment3End = poseFactory.of(8.8, 67, 270);
    private  Pose point3Start = poseFactory.of(8.8, 67, 270);
    private  Pose point3 = poseFactory.of(8.8, 95.4592, 270);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(point2Segment1Start, point2Segment1End)).until(0.6, Interpolator.tangent.reverse()).until(1, Interpolator.linear(point2Segment3Start, point2Segment3End)));
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3).with(
                Constants.foresightConfig.maxPathSpeed.at(0.5),             // Caps speed to 50% of max achievable velocity
                Constants.foresightConfig.maxAccelerationConstraint.at(30.0), // Caps acceleration to 30 in/s²
                Constants.foresightConfig.maxBrakingPower.at(0.15)          // Lowers reverse braking power cap
        );
    }

    public void turnBlue() {
        poseFactory = poseFactory.mirrorX(70.75);
          Pose start = poseFactory.of(57.0573, 7.8238, 180);
          Pose path1 = poseFactory.of(8.8, 8.8, 180);
          Pose point2 = poseFactory.of(8.8, 67, 270);
          Pose point2Control1 = poseFactory.of(45.9835, 62.0698, 0);
          Pose point2Segment1Start = poseFactory.of(8.8, 67, 180);
          Pose point2Segment1End = poseFactory.of(8.8, 67, 180);
          Pose point2Segment3Start = poseFactory.of(8.8, 67, 270);
          Pose point2Segment3End = poseFactory.of(8.8, 67, 270);
          Pose point3Start = poseFactory.of(8.8, 67, 270);
          Pose point3 = poseFactory.of(8.8, 95.4592, 270);
    }
}
