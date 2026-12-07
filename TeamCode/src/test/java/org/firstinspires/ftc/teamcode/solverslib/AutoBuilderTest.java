package org.firstinspires.ftc.teamcode.solverslib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.pedropathing.paths.Path;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.command.FunctionalCommand;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.Subsystem;

import org.firstinspires.ftc.teamcode.pathplanner.AutoReader;
import org.firstinspires.ftc.teamcode.pathplanner.NamedCommands;
import org.firstinspires.ftc.teamcode.pathplanner.PathPlannerFiles;
import org.firstinspires.ftc.teamcode.pathplanner.PathPlannerPaths;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The fixture autos as SolversLib commands, run on the laptop with a pretend drive. */
public class AutoBuilderTest {

    private static final PathPlannerFiles FILES = new PathPlannerFiles(null, new File("src/test/resources/pathplanner"));

    private final List<String> ran = new ArrayList<>();         // named commands, in the order they ran
    private final List<String> steps = new ArrayList<>();       // what onStep was told
    private final List<Double> speedCaps = new ArrayList<>();   // in the order they were applied
    private double progress = 1e9;                              // how far along every pretend path is (waypoints)
    private boolean markersReached = true;
    private boolean ready = true;                               // the ifReady condition
    private final Subsystem drive = new Subsystem() {};

    @Before
    @After
    public void resetScheduler() {
        CommandScheduler.getInstance().reset();
    }

    /** Every kind of box runs, in order; the deadline and the race stop the never-ending "forever". */
    @Test
    public void everyKindOfBoxRunsInOrder() throws Exception {
        run(build("Every Box"));
        assertEquals("a", ran.get(0));
        assertEquals("d", ran.get(ran.size() - 1));
        assertTrue(ran.containsAll(Arrays.asList("b", "m", "c")));
        assertEquals(2, ran.stream().filter("forever"::equals).count());
        assertEquals(7, ran.size());
        assertTrue(steps.contains("path Test Line"));
        assertTrue(steps.contains("marker m"));
    }

    @Test
    public void markerNotReachedDoesNotRun() throws Exception {
        markersReached = false;
        run(build("Every Box"));
        assertTrue(!ran.contains("m"));
        assertTrue(ran.contains("d"));
    }

    @Test
    public void eachPathSetsItsOwnSpeedCap() throws Exception {
        run(build("Speeds"));
        assertEquals(Arrays.asList(PathPlannerPaths.NO_SPEED_CAP, 19.685, PathPlannerPaths.NO_SPEED_CAP), rounded(speedCaps));
    }

    /** A constraint zone (0.25 to 0.75, 0.2 m/s) caps its stretch, then the path's own cap (0.5 m/s) comes back. */
    @Test
    public void constraintZoneCapsItsStretchThenThePathsCapReturns() throws Exception {
        Command auto = build("Zone");
        progress = 0;
        CommandScheduler.getInstance().schedule(auto);
        CommandScheduler.getInstance().run();
        assertEquals(Arrays.asList(19.685), rounded(speedCaps));
        progress = 0.5;
        CommandScheduler.getInstance().run();
        assertEquals(Arrays.asList(19.685, 7.874), rounded(speedCaps));
        progress = 0.8;
        CommandScheduler.getInstance().run();
        CommandScheduler.getInstance().run();
        assertEquals(Arrays.asList(19.685, 7.874, 19.685), rounded(speedCaps));
    }

    /** If Branch: a, then (ifReady: b), then (ifNotReady: c, d). */
    @Test
    public void conditionRunsOnlyItsOwnGroup() throws Exception {
        run(build("If Branch"));
        assertEquals(Arrays.asList("a", "b"), ran);
        ran.clear();
        ready = false;
        run(build("If Branch"));
        assertEquals(Arrays.asList("a", "c", "d"), ran);
    }

    @Test
    public void conditionOutsideTheFirstBoxIsRefused() throws Exception {
        assertBuildFails("If Not First", "first box of a Sequential group");
    }

    @Test
    public void unknownNameSaysWhichNamesTheRobotHas() throws Exception {
        assertBuildFails("Unknown Name", "no named command \"nope\". It has: a, b, c, d, m, forever");
    }

    @Test
    public void twoPathsAtOnceIsRefused() throws Exception {
        assertBuildFails("Two Paths At Once", "same part of the robot");
    }

    //================================================================================

    /** A builder with a pretend drive: a path takes 3 loops and lasts until progress reaches its end. */
    private Command build(String auto) throws Exception {
        NamedCommands<Command> commands = new NamedCommands<>();
        for (String name : new String[] {"a", "b", "c", "d", "m"}) commands.register(name, () -> new InstantCommand(() -> ran.add(name)));
        commands.register("forever", () -> new RunCommand(() -> {}).beforeStarting(() -> ran.add("forever")));
        commands.condition("ifReady", () -> ready).condition("ifNotReady", () -> !ready);
        AutoBuilder builder = new AutoBuilder(commands, null, drive, steps::add) {
            @Override
            protected Command follow(Path path) {
                int[] loops = {0};
                return new FunctionalCommand(() -> {}, () -> loops[0]++, interrupted -> {}, () -> loops[0] >= 3 && progress >= 1, drive);
            }

            @Override
            protected Command speedCap(double maxInchesPerSecond) {
                return new InstantCommand(() -> speedCaps.add(maxInchesPerSecond));
            }

            @Override
            protected boolean reached(Path path, double position) {
                return markersReached && position <= progress;
            }
        };
        return builder.build(new AutoReader(FILES, false).read(auto));
    }

    private void run(Command auto) {
        CommandScheduler.getInstance().schedule(auto);
        for (int loop = 0; loop < 50 && auto.isScheduled(); loop++) CommandScheduler.getInstance().run();
        assertTrue("the auto finished", !auto.isScheduled());
    }

    private void assertBuildFails(String auto, String messagePart) throws Exception {
        try {
            build(auto);
            fail("built " + auto);
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(messagePart));
        }
    }

    private static List<Double> rounded(List<Double> values) {
        List<Double> out = new ArrayList<>();
        for (double v : values) out.add(Double.isInfinite(v) ? v : Math.round(v * 1000) / 1000.0);
        return out;
    }
}
