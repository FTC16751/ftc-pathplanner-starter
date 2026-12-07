package org.firstinspires.ftc.teamcode.ivy.example;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * An example mechanism: one motor that pulls game pieces in or pushes them out. Ivy has no Subsystem
 * class: any object can be a requirement, so every command that moves the motor requires this Intake,
 * and two of them never run at once (the newer one interrupts the older).
 *
 * The methods do the work; the commands wrap them for gamepad buttons and PathPlanner named commands.
 */
public class Intake {

    public static final double POWER = 1.0;

    private final DcMotorEx motor;

    /** "intake" is the motor's name in the robot's configuration on the Driver Hub. */
    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "intake");
        motor.setDirection(DcMotorSimple.Direction.FORWARD);   // flip if "in" pushes out
    }

    public void in()   { motor.setPower(POWER); }
    public void out()  { motor.setPower(-POWER); }
    public void stop() { motor.setPower(0); }

    /** Turn on and finish at once; the intake keeps running until told otherwise. */
    public Command inCommand()   { return instant(this::in).requiring(this); }
    public Command outCommand()  { return instant(this::out).requiring(this); }
    public Command stopCommand() { return instant(this::stop).requiring(this); }

    /** In for as long as the command runs, then stop: for a held button, or a Deadline group in PathPlanner. */
    public Command holdInCommand()  { return infinite(this::in).setEnd(end -> stop()).requiring(this); }
    public Command holdOutCommand() { return infinite(this::out).setEnd(end -> stop()).requiring(this); }
}
