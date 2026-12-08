# AGENTS.md

For AI coding agents (Claude Code, Codex, Copilot, Cursor...) working in this repo. People: start with
[README.md](README.md).

An FTC robot project: FIRST's FtcRobotController SDK + Pedro Pathing 3 + a command library (SolversLib or
Ivy, maybe both), with autos drawn in PathPlanner (an FRC tool) and read by the robot at INIT.

## Versions (don't change them without a reason)

| What | Version | Trap |
|---|---|---|
| FTC SDK | 12.0 (BIOBUZZ 2026-27) | |
| Pedro Pathing | `com.pedropathing:revhub:3.0.2`, `tuning:1.0.3` | Pedro 2.x code (`follower.followPath`, `PathChain` builders from old tutorials) does not compile on 3.x. Read the 3.x API from the jar, not from memory. |
| SolversLib | `org.solverslib:core` and `pedroPathing` **0.3.6** | 0.3.3-0.3.5 only work with Pedro 2.x. Never add FTCLib next to it (same classes, different package). |
| Ivy | `com.pedropathing.ivy:core` and `pedro` 1.1.1 | |
| PathPlanner files | format `2025.0` | Another version reads, with a "Note" at INIT. |

Dependencies live in `build.dependencies.gradle`.

## Build and test

```bash
./gradlew :TeamCode:testDebugUnitTest          # laptop tests, no robot (JUnit 4)
./gradlew :TeamCode:assembleDebug              # the robot app
./gradlew :TeamCode:pushAutos                  # copy PathPlanner files to a connected robot (adb)
```

- On an Apple silicon Mac without Rosetta, `assembleDebug` fails in a strip task ("bad CPU type"): FIRST's
  `build.common.gradle` pins NDK 21.3, which is Intel-only. Ask the person to install Rosetta
  (`softwareupdate --install-rosetta`); don't edit FIRST's file. The laptop tests don't need it.
- Run the tests after every change. `RepoAutosTest` reads every auto in `src/main/deploy/pathplanner` and
  fails on a named command the robot doesn't have.
- Unit tests run with `returnDefaultValues = true`: Android/FTC classes exist but return 0/null. Test logic
  in classes that don't touch hardware (see `StopCheck`, `IntakeLoad`, `AutoReader`).
- A command library test must reset its scheduler before and after each test (see the `AutoBuilderTest`s).

## Units and coordinates

- **Pedro:** inches, radians, counter-clockwise positive. Field frame from the Pedro Visualizer: origin at
  the red/audience corner, +x toward blue, +y away from the audience, 141.5 in square, centre (70.75, 70.75).
- **PathPlanner files:** metres and degrees, same origin and axes (with the field image in `doc/pathplanner`).
  `PathPlannerPaths` converts; never convert by hand anywhere else.
- **Telemetry and docs for people:** inches and degrees.
- Red's half is x < 70.75. An auto drawn on the other half runs turned 180 degrees about the centre
  (`PathPlannerPaths.turned180`), so one auto serves both alliances. BIOBUZZ facts: [doc/BIOBUZZ_FIELD.md](doc/BIOBUZZ_FIELD.md).

## Where things go

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
  pedro/Constants.java      drivetrain motor names, Pinpoint, tuned numbers (AutoTune writes these)
  pedro/procedures/         copied from Pedro's Quickstart: don't edit; refresh from the Quickstart
  pathplanner/              library-free reader and helpers: no SolversLib or Ivy imports here
  solverslib/ , ivy/        one adapter each: AutoBuilder, the OpMode base, example/
TeamCode/src/main/deploy/pathplanner/   PathPlanner's project (PathPlanner writes it; edit by hand only for small fixes)
TeamCode/src/test/                      laptop tests; fixtures in src/test/resources/pathplanner
```

A team's own robot code goes in its own package next to `example/` (e.g. `solverslib/robot/`), copied from
the example and renamed.

## Rules for code here

- **Mechanism = subsystem.** SolversLib: extend `SubsystemBase`. Ivy: a plain class, used as the requirement
  (`requiring(this)`). Methods do the work; small methods return commands that wrap them.
- **Every command requires every mechanism it moves.** A command that drives the robot requires `drive`
  (SolversLib) or `follower` (Ivy), as paths do. Subsystems never call each other's methods; a command that
  needs two requires both.
- **Named commands are recipes:** `commands.register("name", () -> new ...)` or `mechanism::fooCommand`,
  never one command object shared. SolversLib refuses a command in two groups.
- **Register a new name in `RepoAutosTest.NAMES`** (or `CONDITIONS`) too, or the test fails on autos using it.
- **Conditions** (`commands.condition`) only work as the first box of a Sequential group.
- **Logic without hardware gets a laptop test.** Hardware reads stay in the subsystem; the decision goes in
  a plain class fed numbers (`IntakeLoad` is the pattern).
- **SolversLib:** always `CommandScheduler.getInstance()`, never a saved copy: `reset()` replaces it. Reset
  it first in `init()`, before any subsystem is built (a `SubsystemBase` registers itself when built).
- **Pedro paths run through `AutoBuilder.follow`.** SolversLib: `FollowPathCommand`; Ivy:
  `PedroCommands.follow`. Call `follower.update()` exactly once per loop (`PathPlannerOpMode.loop()` does).
- **Don't rename** the named commands or the OpModes' `@Autonomous` names in an existing team's code: their
  autos and Driver Hub lists use them.

## What runs when (PathPlannerOpMode)

1. `init()`: reset the scheduler, build the follower, register the waits, `registerCommands()`, list the
   autos in `autoFolder()`, build the chosen one (problems show at INIT).
2. `init_loop()`: X/B alliance, D-pad picks the auto, telemetry says where to put the robot.
3. `start()`: clock reset, pose set to the auto's start, auto scheduled.
4. `loop()`: `follower.update()`, `periodic()`, the scheduler, telemetry.

Named commands every robot has: `waitUntilStopped`, `waitUntilTimeLeft<N>`. Recipes for using them:
[doc/AUTO_COOKBOOK.md](doc/AUTO_COOKBOOK.md).

## Skills

`.claude/skills/` has step-by-step skills (Claude Code loads them; other agents can read them as docs):
`add-mechanism`, `make-auto`, `tune-pedro`, `pull-robot-log`, `push-autos`.

## Don't

- Don't commit `local.properties` or anything in `build/`.
- Don't edit FIRST's `FtcRobotController/` module or `pedro/procedures/`.
- Don't push to a robot, run an OpMode or change hub settings unless the person asks: robots move.
