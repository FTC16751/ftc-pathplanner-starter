package org.firstinspires.ftc.teamcode.solverslib.example;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;

import org.firstinspires.ftc.teamcode.pathplanner.NamedCommands;
import org.firstinspires.ftc.teamcode.solverslib.SolversPathPlannerOpMode;

/**
 * Runs any auto in PathPlanner's "Example" auto folder. Pick it with the D-pad during INIT.
 *
 * The names below are what students type in PathPlanner's Named Command boxes:
 * intakeIn, intakeOut, intakeStop, intakeHold, spinUp, shootAll, spinDown; the conditions ifIntakeLoaded
 * and ifIntakeEmpty; and every robot's waitUntilStopped and waitUntilTimeLeft<N> (PathPlannerOpMode).
 */
@Autonomous(name = "SolversLib: PathPlanner Auto", group = "Example", preselectTeleOp = "SolversLib: Example TeleOp")
public class ExampleSolversAuto extends SolversPathPlannerOpMode {

    @Override
    protected String autoFolder() {
        return "Example";
    }

    @Override
    protected void registerCommands(NamedCommands<Command> commands) {
        IntakeSubsystem intake = new IntakeSubsystem(hardwareMap);
        commands.register("intakeIn", intake::inCommand)
                .register("intakeOut", intake::outCommand)
                .register("intakeStop", intake::stopCommand)
                .register("intakeHold", intake::holdInCommand)
                .condition("ifIntakeLoaded", intake::held)
                .condition("ifIntakeEmpty", () -> !intake.held());
        LauncherSubsystem launcher = new LauncherSubsystem(hardwareMap);
        commands.register("spinUp", launcher::spinUpCommand)
                .register("shootAll", launcher::shootAllCommand)
                .register("spinDown", launcher::spinDownCommand);
    }
}
