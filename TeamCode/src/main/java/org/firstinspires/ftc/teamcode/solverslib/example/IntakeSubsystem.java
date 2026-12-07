package org.firstinspires.ftc.teamcode.solverslib.example;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.StartEndCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;

/**
 * An example subsystem: one motor that pulls game pieces in or pushes them out. A subsystem owns its
 * hardware; only commands that require it may move it, so two commands never fight over the motor.
 *
 * The methods do the work; the commands wrap them for gamepad buttons and PathPlanner named commands.
 */
public class IntakeSubsystem extends SubsystemBase {

    public static final double POWER = 1.0;

    private final DcMotorEx motor;

    /** "intake" is the motor's name in the robot's configuration on the Driver Hub. */
    public IntakeSubsystem(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "intake");
        motor.setDirection(DcMotorSimple.Direction.FORWARD);   // flip if "in" pushes out
    }

    public void in()   { motor.setPower(POWER); }
    public void out()  { motor.setPower(-POWER); }
    public void stop() { motor.setPower(0); }

    /** Turn on and finish at once; the intake keeps running until told otherwise. */
    public Command inCommand()   { return new InstantCommand(this::in, this); }
    public Command outCommand()  { return new InstantCommand(this::out, this); }
    public Command stopCommand() { return new InstantCommand(this::stop, this); }

    /** In for as long as the command runs, then stop: for whileHeld, or a Deadline group in PathPlanner. */
    public Command holdInCommand()  { return new StartEndCommand(this::in, this::stop, this); }
    public Command holdOutCommand() { return new StartEndCommand(this::out, this::stop, this); }
}
