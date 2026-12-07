package org.firstinspires.ftc.teamcode.solverslib;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandBase;
import com.seattlesolvers.solverslib.command.ConditionalCommand;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.ParallelDeadlineGroup;
import com.seattlesolvers.solverslib.command.ParallelRaceGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.pathplanner.AutoStep;
import org.firstinspires.ftc.teamcode.pathplanner.NamedCommands;
import org.firstinspires.ftc.teamcode.pathplanner.PathPlannerPaths;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * An AutoStep tree (a PathPlanner auto, AutoReader) as ONE SolversLib command:
 *
 *   PathPlanner box     SolversLib
 *   Sequential Group    SequentialCommandGroup   one after another
 *   Parallel Group      ParallelCommandGroup     together; done when ALL are done
 *   Deadline Group      ParallelDeadlineGroup    together; done when the FIRST one is done
 *   Race Group          ParallelRaceGroup        together; done when ANY one is done
 *   Wait                WaitCommand
 *   Named Command       the robot's command by that name (NamedCommands)
 *   Follow Path         FollowPathCommand (holds the end pose), with the path's markers and zones
 *                       running beside it in a ParallelDeadlineGroup
 *
 * A Sequential group whose first box is a condition's name becomes a ConditionalCommand.
 */
public class AutoBuilder {

    private final NamedCommands<Command> commands;
    private final Follower follower;
    private final Subsystem drive;
    private final Consumer<String> onStep;

    /**
     * @param drive  what every path requires, so SolversLib refuses two paths at once
     * @param onStep told each path, named command and marker's name as it starts (telemetry)
     */
    public AutoBuilder(NamedCommands<Command> commands, Follower follower, Subsystem drive, Consumer<String> onStep) {
        this.commands = commands;
        this.follower = follower;
        this.drive = drive;
        this.onStep = onStep;
    }

    public Command build(AutoStep step) {
        switch (step.type) {
            case NAMED:      return announced(step.name, commands.get(step.name));
            case WAIT:       return new WaitCommand(Math.round(step.waitSeconds * 1000));
            case PATH:       return path(step.path);
            case SEQUENTIAL: return sequential(step);
            default:         return together(step.type, all(step.children));
        }
    }

    private Command[] all(List<AutoStep> steps) {
        Command[] built = new Command[steps.size()];
        for (int i = 0; i < built.length; i++) built[i] = build(steps.get(i));
        return built;
    }

    /** If the first box is a condition, the rest of the group runs only if it is true when the group starts. */
    private Command sequential(AutoStep step) {
        AutoStep first = step.children.isEmpty() ? null : step.children.get(0);
        BooleanSupplier condition = first != null && first.type == AutoStep.Type.NAMED ? commands.condition(first.name) : null;
        if (condition == null) return new SequentialCommandGroup(all(step.children));
        Command rest = new SequentialCommandGroup(all(step.children.subList(1, step.children.size())));
        return new ConditionalCommand(rest, new InstantCommand(), () -> {
            boolean yes = condition.getAsBoolean();
            onStep.accept(first.name + (yes ? ": yes, runs its group" : ": no, skips its group"));
            return yes;
        });
    }

    /** SolversLib refuses two commands that need the same subsystem in one group. */
    private Command together(AutoStep.Type type, Command[] children) {
        try {
            switch (type) {
                case PARALLEL: return new ParallelCommandGroup(children);
                case RACE:     return new ParallelRaceGroup(children);
                default:       return new ParallelDeadlineGroup(children[0], Arrays.copyOfRange(children, 1, children.length));
            }
        } catch (IllegalArgumentException sameSubsystem) {
            throw new IllegalArgumentException("a " + type.name().toLowerCase() + " group has two commands using the same"
                    + " part of the robot at once (two paths?): put one after the other instead");
        }
    }

    /** Follow Path: set its speed cap and drive it, while its markers and zones run beside it. */
    private Command path(AutoStep.PathStep step) {
        Path path = step.pedroPath;
        Command follow = announced("path " + step.name, new SequentialCommandGroup(speedCap(step.maxSpeed), follow(path)));
        List<Command> beside = new ArrayList<>();
        for (AutoStep.Marker marker : step.markers) {
            Command action = announced("marker " + marker.name, build(marker.command));
            if (!Double.isNaN(marker.end)) action = action.raceWith(new WaitUntilCommand(() -> reached(path, marker.end)));
            beside.add(new SequentialCommandGroup(new WaitUntilCommand(() -> reached(path, marker.start)), action));
        }
        for (AutoStep.SpeedZone zone : step.zones) {
            beside.add(new SequentialCommandGroup(
                    new WaitUntilCommand(() -> reached(path, zone.start)),
                    announced("zone " + zone.name, speedCap(zone.maxSpeed)),
                    new WaitUntilCommand(() -> reached(path, zone.end)),
                    announced("zone " + zone.name + " ends", speedCap(step.maxSpeed))));
        }
        if (beside.isEmpty()) return follow;
        beside.add(0, follow);   // the path is the deadline: when it arrives, a marker still waiting or running is stopped
        return together(AutoStep.Type.DEADLINE, beside.toArray(new Command[0]));
    }

    //================================================================================
    // PEDRO (laptop tests replace these three)
    //================================================================================

    /** Follow the path and hold its end pose until the next move. */
    protected Command follow(Path path) {
        FollowPathCommand follow = new FollowPathCommand(follower, path, true);
        follow.addRequirements(drive);
        return follow;
    }

    protected Command speedCap(double maxInchesPerSecond) {
        return new InstantCommand(() -> PathPlannerPaths.setSpeedCap(follower, maxInchesPerSecond));
    }

    protected boolean reached(Path path, double position) {
        return PathPlannerPaths.reached(follower, path, position);
    }

    /** The command, telling onStep its name as it starts (not a print in a group: that would start it a loop late). */
    private Command announced(String name, Command command) {
        CommandBase wrapped = new CommandBase() {
            @Override public void initialize() { onStep.accept(name); command.initialize(); }
            @Override public void execute() { command.execute(); }
            @Override public boolean isFinished() { return command.isFinished(); }
            @Override public void end(boolean interrupted) { command.end(interrupted); }
        };
        wrapped.addRequirements(command.getRequirements().toArray(new Subsystem[0]));
        return wrapped;
    }
}
