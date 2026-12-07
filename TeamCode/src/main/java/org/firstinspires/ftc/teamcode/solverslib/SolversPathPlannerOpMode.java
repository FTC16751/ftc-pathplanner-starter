package org.firstinspires.ftc.teamcode.solverslib;

import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;

import org.firstinspires.ftc.teamcode.pathplanner.AutoStep;
import org.firstinspires.ftc.teamcode.pathplanner.PathPlannerOpMode;

import java.util.function.BooleanSupplier;

/**
 * PathPlannerOpMode on SolversLib's command scheduler. A robot's PathPlanner auto extends this (see
 * ExampleSolversAuto): autoFolder() and registerCommands().
 *
 * Always CommandScheduler.getInstance(): reset() replaces the scheduler, so a saved one goes stale.
 */
public abstract class SolversPathPlannerOpMode extends PathPlannerOpMode<Command> {

    /** What every path requires. A named command that drives the robot should require it too. */
    protected final Subsystem drive = new Subsystem() {};

    @Override
    protected void resetCommands() {
        CommandScheduler.getInstance().reset();
    }

    @Override
    protected Command build(AutoStep auto) {
        return new AutoBuilder(commands, follower, drive, this::onStep).build(auto);
    }

    @Override
    protected Command waitUntil(BooleanSupplier condition) {
        return new WaitUntilCommand(condition);
    }

    @Override
    protected void schedule(Command auto) {
        CommandScheduler.getInstance().schedule(auto);
    }

    @Override
    protected void runCommands() {
        CommandScheduler.getInstance().run();
    }
}
