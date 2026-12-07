package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * Your robot, as Pedro Pathing sees it: a mecanum drivetrain and a goBILDA Pinpoint. Everything in the
 * robot that drives with Pedro (AutoTune, the example OpModes) builds its Follower here.
 *
 * Fill it in with AutoTune (http://192.168.43.1:10158 on the robot's Wi-Fi, after a deploy):
 *   1. Mecanum procedure: motor names and directions go in MECANUM.
 *   2. Pinpoint procedure: pod offsets and directions go in PINPOINT.
 *   3. Foresight procedure: it prints a lambda; paste its lines into FORESIGHT.
 * Until step 3 is done Pedro cannot follow a path. Pedro's docs: https://pedropathing.com
 *
 * Pedro's poses are field coordinates in inches from the field's corner, heading in radians,
 * counter-clockwise: the same numbers as the Pedro Visualizer and (with this repo's field image)
 * PathPlanner.
 */
public class Constants {

    /** Motor names exactly as in the robot's configuration on the Driver Hub. */
    public static final MecanumConfig MECANUM = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeft");
        c.backLeftName.set("backLeft");
        c.frontRightName.set("frontRight");
        c.backRightName.set("backRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    /** The Pinpoint. Offsets: how far the X (forward) pod sits LEFT of the robot's centre, the Y pod FORWARD of it. */
    public static final PinpointConfig PINPOINT = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.0);
        c.yPodOffset.set(0.0);
        c.offsetUnits.set(DistanceUnit.MM);
        c.globalDistanceUnit.set(DistanceUnit.INCH);   // poses in inches, like PathPlanner's field after conversion
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    });

    /** Paste the lines of the lambda AutoTune's Foresight procedure prints in here. */
    public static final ForesightConfig FORESIGHT = new ForesightConfig(c -> {
    });

    public static PinpointLocalizer localizer(HardwareMap hardwareMap) {
        return new PinpointLocalizer(hardwareMap, PINPOINT);
    }

    public static Mecanum drivetrain(HardwareMap hardwareMap) {
        return new Mecanum(hardwareMap, MECANUM);
    }

    public static Foresight foresight() {
        return new Foresight(FORESIGHT);
    }

    /** The Follower your OpModes drive with. Build ONE per OpMode: each one opens the Pinpoint. */
    public static Follower createFollower(HardwareMap hardwareMap) {
        return new Follower(localizer(hardwareMap), drivetrain(hardwareMap), foresight());
    }
}
