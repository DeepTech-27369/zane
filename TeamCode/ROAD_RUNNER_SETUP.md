# Road Runner setup

Road Runner **0.5.6** is installed from the `quickstart1` branch referenced by
[Learn Road Runner](https://learnroadrunner.com/installing.html).
Upstream source: https://github.com/acmerobotics/road-runner-quickstart
Commit: `2f14a30cfbe287c492dd177a8ad4b4ceaa97b85a`.
FTC SDK 12.0.0 and the existing TeleOps are retained. FTC Dashboard is 0.6.0.

## Robot configuration

The active tuning OpModes use `auto/roadrunner/SampleTankDrive.java`, based on the existing
Tank Drive TeleOp. All Road Runner samples use Pinpoint localization:

| Position | Hardware configuration name | Direction |
| --- | --- | --- |
| Left rear | `left` | Reverse |
| Left front | `left2` | Reverse |
| Right rear | `right` | Forward |
| Right front | `right2` | Forward |
| Pinpoint odometry computer | `pinpoint` | goBILDA Pinpoint device on I2C port 2 |

Localization uses the Pinpoint's two odometry pods and internal IMU, in inches
and radians. No Control Hub IMU is required by Road Runner. The drive-motor
encoders remain available for motor velocity control/tuning and logging.
Mecanum-only strafing and unused tracking-wheel examples have been removed.
`MotorDirectionDebugger` is enabled: X = left front, Y = right front, B = right
rear, A = left rear, at 20% power by default. Raise the wheels before using it.

## Pinpoint configuration

In the Driver Station robot configuration, choose the hub's **I2C bus/port 2**,
select **goBILDA Pinpoint Odometry Computer**, and name it **pinpoint** (lowercase).
Save and activate the configuration. The code uses the hardware name, not a
hardcoded port number.

`auto/roadrunner/PinpointConstants.java` selects the **4-Bar pod** preset, based
on the reported hardware. Confirm that the pods are actually 4-Bar models.
The sideways-rolling pod is configured 20 cm behind the robot center, using the
reported measurement (`Y_POD_OFFSET_INCHES = -20.0 / 2.54`). The forward-rolling
pod's sideways offset remains unmeasured (`X_POD_OFFSET_INCHES = Double.NaN`),
so initialization preserves its stored value. That value still needs verification.
The offset definitions are:

- `X_POD_OFFSET_INCHES`: sideways distance from robot center to the forward-rolling
  pod's wheel contact point. Left positive; right negative.
- `Y_POD_OFFSET_INCHES`: forward distance from robot center to the sideways-rolling
  pod's wheel contact point. Front positive; behind the center negative.

The computer's mounting location does not determine these offsets. A rear-mounted
pair still needs both measurements; do not guess based on robot size.

Run **Pinpoint Test** in the **RR Tuning** group first. It powers no motors and
shows status, pod counts, position, heading, and the currently stored offsets.
Keep the robot still during Init for IMU calibration; wait for **READY**. Move it
by hand: forward must increase X, left must increase Y, and a counterclockwise
turn must increase heading. Reverse the relevant direction in PinpointConstants
if necessary. Measure a known distance to verify the pod preset.

All Road Runner samples calibrate Pinpoint during Init and use its pose/velocity.
Initialization reports an error if the sensor does not become ready; a sensor
fault during a sample stops that sample and clears motor power.

## Before driving a trajectory

1. Fill in `auto/roadrunner/DriveConstants.java`: motor ticks per output revolution, maximum
   RPM, wheel radius (inches), external gear ratio, and approximate tank track
   width. These drive/feedforward parameters still contain upstream placeholders.
   Also measure the Pinpoint pod offsets above.
2. Use `MotorDirectionDebugger` to verify motor directions, then check positive
   motor encoder counts if using hub velocity control. Verify Pinpoint readings
   with `Pinpoint Test` before driving.
3. Run `LocalizationTest` and check that reported movement matches measured motion.
4. Follow the guide to tune feedforward, straight-line distance, track width,
   turns, and follower PID. Tank follower gains are `AXIAL_PID`, `CROSS_TRACK_PID`,
   and `HEADING_PID` in `SampleTankDrive.java`; they initially equal zero.
5. Save values changed in Dashboard back into the Java files; live edits do not
   persist after restarting the app.

Build/deploy the TeamCode module from Android Studio. Connect to the robot Wi-Fi,
then open http://192.168.43.1:8080/dash for a Control Hub (or
http://192.168.49.1:8080/dash for a phone controller). Tuning OpModes appear in the
`RR Tuning` group. Installing the library does not complete physical robot tuning.

Build from a terminal with Android Studio's bundled JDK:

```sh
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :TeamCode:assembleDebug
```

## Source organization and autonomous use

`auto/roadrunner` contains drivetrain support, trajectory sequences, and utilities.
`auto/tuning` contains the quickstart tuning and example OpModes. Folder names do
not determine when code runs: select an `@Autonomous` OpMode on the Driver Station
to run it during autonomous. An autonomous routine in `auto` can instantiate
`org.firstinspires.ftc.teamcode.auto.roadrunner.SampleTankDrive` and call
`trajectoryBuilder(...)` / `followTrajectory(...)` after `waitForStart()`.
Pass `this::opModeIsActive` to the drive constructor, as all included samples do,
so blocking trajectory following exits when Stop is pressed.
The existing TeleOp classes do not instantiate Road Runner.

## Tank sample and tuner reference

| OpMode | Purpose |
| --- | --- |
| MotorDirectionDebugger | Check each of the four drive motors individually |
| Pinpoint Test | Sensor-only check of Pinpoint status, pod counts, pose, offsets |
| LocalizationTest | Drive forward/back and turn; verify Pinpoint pose |
| MaxVelocityTuner | Measure straight-line speed and velocity feedforward |
| MaxAngularVeloTuner | Measure turning speed |
| AutomaticFeedforwardTuner | Estimate kV, kStatic, kA from straight-line motion |
| ManualFeedforwardTuner | Tune feedforward with a forward/back motion profile |
| DriveVelocityPIDTuner | Tune hub velocity PID, only if RUN_USING_ENCODER is true |
| StraightTest | Follow a straight trajectory |
| TrackWidthTuner | Estimate effective tank track width using Pinpoint heading |
| TurnTest | Turn in place |
| BackAndForth | Tune axial tracking while driving forward/back |
| FollowerPIDTuner | Follow a square using forward segments and in-place turns |
| SplineTest | Follow forward and reverse tangent-heading curves |

Tank trajectories must keep the robot heading aligned with the path tangent
(or opposite the tangent for reverse motion). Use forward/back, splineTo, and
turns. The shared upstream trajectory builder still exposes holonomic methods;
do not use strafe or independently interpolated heading paths on this robot.
