package org.firstinspires.ftc.teamcode.ivy.example;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.ivy.IvyPathPlannerOpMode;
import org.firstinspires.ftc.teamcode.pathplanner.NamedCommands;

/**
 * Runs any auto in PathPlanner's "Example" auto folder. Pick it with the D-pad during INIT.
 *
 * The names below are what students type in PathPlanner's Named Command boxes:
 * intakeIn, intakeOut, intakeStop, intakeHold. The same names as ExampleSolversAuto, so the same
 * PathPlanner autos run on either library.
 */
@Autonomous(name = "Ivy: PathPlanner Auto", group = "Example", preselectTeleOp = "Ivy: Example TeleOp")
public class ExampleIvyAuto extends IvyPathPlannerOpMode {

    @Override
    protected String autoFolder() {
        return "Example";
    }

    @Override
    protected void registerCommands(NamedCommands<Command> commands) {
        Intake intake = new Intake(hardwareMap);
        commands.register("intakeIn", intake::inCommand)
                .register("intakeOut", intake::outCommand)
                .register("intakeStop", intake::stopCommand)
                .register("intakeHold", intake::holdInCommand);
    }
}
