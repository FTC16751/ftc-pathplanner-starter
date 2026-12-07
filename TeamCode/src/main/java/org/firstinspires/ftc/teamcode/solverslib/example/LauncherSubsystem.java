package org.firstinspires.ftc.teamcode.solverslib.example;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.StartEndCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;

/**
 * An example launcher: a flywheel motor held at a speed by the hub's velocity control, and a feeder motor
 * that pushes everything the robot holds into it. Change the numbers for your launcher.
 *
 * In PathPlanner: spinUp early (it finishes at once and the wheel keeps spinning, so the robot drives on),
 * shootAll once in place, spinDown at the end.
 */
public class LauncherSubsystem extends SubsystemBase {

    /** Flywheel speed, encoder ticks per second. Find yours by trying shots. */
    public static double SPEED_TPS = 1500;
    /** Within this of SPEED_TPS is at speed. */
    public static double TOLERANCE_TPS = 50;
    /** If not at speed after this long (a low battery), feed anyway. */
    public static long SPIN_UP_TIMEOUT_MS = 2000;
    /** How long the feeder runs: long enough to empty the robot. */
    public static long FEED_MS = 1500;

    private final DcMotorEx launcher;
    private final DcMotor feeder;

    /** "launcher" and "feeder" are the motors' names in the robot's configuration on the Driver Hub. */
    public LauncherSubsystem(HardwareMap hardwareMap) {
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);   // setVelocity needs the encoder
        launcher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);   // let the wheel coast down
        feeder = hardwareMap.get(DcMotor.class, "feeder");
    }

    public void spin()       { launcher.setVelocity(SPEED_TPS); }
    public void spinStop()   { launcher.setVelocity(0); }
    public void feed()       { feeder.setPower(1); }
    public void feedStop()   { feeder.setPower(0); }
    public boolean atSpeed() { return Math.abs(launcher.getVelocity() - SPEED_TPS) < TOLERANCE_TPS; }

    /** Start the flywheel and finish at once. */
    public Command spinUpCommand()   { return new InstantCommand(this::spin, this); }
    public Command spinDownCommand() { return new InstantCommand(() -> { spinStop(); feedStop(); }, this); }

    /** Spin up if not already, wait until at speed, feed for FEED_MS. The feeder stops even if interrupted. */
    public Command shootAllCommand() {
        return new SequentialCommandGroup(
                new InstantCommand(this::spin, this),
                new WaitUntilCommand(this::atSpeed).withTimeout(SPIN_UP_TIMEOUT_MS),
                new StartEndCommand(this::feed, this::feedStop, this).withTimeout(FEED_MS));
    }
}
