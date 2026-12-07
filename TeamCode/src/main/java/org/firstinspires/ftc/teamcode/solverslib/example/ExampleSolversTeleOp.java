package org.firstinspires.ftc.teamcode.solverslib.example;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Drive with Pedro and run the intake with commands bound to buttons.
 *   left stick: drive (robot-centric)    right stick x: turn
 *   right bumper (held): intake in       left bumper (held): intake out
 */
@TeleOp(name = "SolversLib: Example TeleOp", group = "Example")
public class ExampleSolversTeleOp extends OpMode {

    private Follower follower;

    @Override
    public void init() {
        CommandScheduler.getInstance().reset();   // first, before any subsystem registers itself
        follower = Constants.createFollower(hardwareMap);
        IntakeSubsystem intake = new IntakeSubsystem(hardwareMap);

        GamepadEx driver = new GamepadEx(gamepad1);
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whileHeld(intake.holdInCommand());
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileHeld(intake.holdOutCommand());
    }

    @Override
    public void loop() {
        // Pedro's robot-centric drive: forward, left, counter-clockwise. Sticks are negative when pushed up / right.
        follower.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        follower.update();
        CommandScheduler.getInstance().run();   // the button bindings and their commands
        telemetry.addData("Pose", "x %.1f  y %.1f  heading %.0f",
                follower.pose().x(), follower.pose().y(), Math.toDegrees(follower.pose().heading()));
    }

    @Override
    public void stop() {
        CommandScheduler.getInstance().reset();
    }
}
