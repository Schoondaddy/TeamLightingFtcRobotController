    package org.firstinspires.ftc.teamcode.reworkedarchitecture.mechanisms;

    import static com.pedropathing.ivy.commands.Commands.waitMs;
    import static com.pedropathing.ivy.groups.Groups.loop;
    import static com.pedropathing.ivy.groups.Groups.sequential;
    import static com.pedropathing.ivy.commands.Commands.instant;

    import androidx.annotation.NonNull;

    import com.pedropathing.ivy.Command;

    import dev.nextftc.hardware.actuators.NextServo;
    import dev.nextftc.robot.Mechanism;

    public class Depollinator implements Mechanism {
        private final NextServo servo = new NextServo("depollinator_servo");
        public Depollinator() {
            servo.setPwmRange(850,1750);
        }
        @NonNull
        @Override
        public Command getDefaultCommand() {
            return Command.build()
                    .setExecute(() -> servo.setPosition(0.0))
                    .setDone(() -> false)
                    .requiring(this);
        }

        public Command deploy() {
            return loop(
                    sequential(
                            instant(() -> servo.setPosition(1.0)),
                            waitMs(100),
                            instant(() -> servo.setPosition(0.96)),
                            waitMs(100)
                    )
            ).requiring(this);
        }

        public Command retractHold() {
            return Command.build()
                    .setExecute(() -> servo.setPosition(0.0))
                    .setDone(() -> false)
                    .requiring(this);
        }
        /* Unneeded with default command, commented out if needed in the future
        public Command retract() {
            return instant(() -> servo.setPosition(0.0)).requiring(this);
        }
        */
    }
