package org.firstinspires.ftc.teamcode.pathplanner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Every auto students saved in PathPlanner (src/main/deploy/pathplanner) reads, for both alliances, and
 * uses only named commands the robot has. Catches a typo on the laptop instead of at INIT on the robot.
 */
public class RepoAutosTest {

    /** The names ExampleSolversAuto and ExampleIvyAuto register. Add yours here when you register one. */
    private static final Set<String> NAMES = new HashSet<>(Arrays.asList("intakeIn", "intakeOut", "intakeStop", "intakeHold"));

    private final PathPlannerFiles files = new PathPlannerFiles(null, new File("src/main/deploy/pathplanner"));

    @Test
    public void everyAutoReadsAndUsesOnlyKnownNames() throws Exception {
        List<String> autos = files.autoNames();
        assertFalse("no autos found", autos.isEmpty());
        for (String auto : autos) {
            for (boolean turned : new boolean[] {false, true}) {
                checkNames(auto, new AutoReader(files, turned).read(auto));
            }
        }
    }

    private static void checkNames(String auto, AutoStep step) {
        if (step.type == AutoStep.Type.NAMED) {
            assertTrue(auto + ": no named command \"" + step.name + "\" (capitals count)", NAMES.contains(step.name));
        }
        for (AutoStep child : step.children) checkNames(auto, child);
        if (step.path != null) {
            for (AutoStep.Marker marker : step.path.markers) checkNames(auto, marker.command);
        }
    }
}
