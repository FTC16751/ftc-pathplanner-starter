package org.firstinspires.ftc.teamcode.solverslib.example;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;

import org.firstinspires.ftc.teamcode.pathplanner.NamedCommands;
import org.firstinspires.ftc.teamcode.solverslib.SolversPathPlannerOpMode;

/**
 * The first auto to run: drivetrain and Pinpoint only, no mechanisms. Runs the autos in PathPlanner's
 * "Drive Only" auto folder ("Drive Test": the example's leave-and-park drive). Tune Pedro first.
 */
@Autonomous(name = "SolversLib: Drive Only Auto", group = "Example")
public class DriveOnlySolversAuto extends SolversPathPlannerOpMode {

    @Override
    protected String autoFolder() {
        return "Drive Only";
    }

    @Override
    protected void registerCommands(NamedCommands<Command> commands) {
        // No mechanisms: only every robot's waitUntilStopped and waitUntilTimeLeft<N>.
    }
}
