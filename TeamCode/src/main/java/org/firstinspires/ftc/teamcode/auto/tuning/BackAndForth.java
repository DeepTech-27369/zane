package org.firstinspires.ftc.teamcode.auto.tuning;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.trajectory.Trajectory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.auto.roadrunner.SampleTankDrive;

/*
 * Op mode for preliminary tuning of the follower PID coefficients (located in the drive base
 * classes). The robot drives back and forth in a straight line indefinitely. Utilization of the
 * dashboard is recommended for this tuning routine. To access the dashboard, connect your computer
 * to the RC's WiFi network. In your browser, navigate to http://192.168.49.1:8080/dash if you're
 * using the RC phone or http://192.168.43.1:8080/dash if you are using the Control Hub. Once
 * you've successfully connected, start the program, and your robot will begin moving forward and
 * backward. You should observe the target position (green) and your pose estimate (blue) and adjust
 * your follower PID coefficients such that you follow the target position as accurately as possible.
 * Tune AXIAL_PID, CROSS_TRACK_PID, and HEADING_PID in SampleTankDrive.
 * These coefficients can be tuned live in dashboard.
 *
 * This opmode is designed as a convenient, coarse tuning for the follower PID coefficients. It
 * is recommended that you use the FollowerPIDTuner opmode for further fine tuning.
 */
@Config
@Autonomous(group = "RR Tuning")
public class BackAndForth extends LinearOpMode {

    public static double DISTANCE = 12.5;

    @Override
    public void runOpMode() throws InterruptedException {
        SampleTankDrive drive = new SampleTankDrive(hardwareMap, this::opModeIsActive);

        try {

            Trajectory trajectoryForward = drive.trajectoryBuilder(new Pose2d())
                    .forward(DISTANCE)
                    .build();

            Trajectory trajectoryBackward = drive.trajectoryBuilder(trajectoryForward.end())
                    .back(DISTANCE)
                    .build();

            waitForStart();
            if (isStopRequested()) return;

            while (opModeIsActive() && !isStopRequested()) {
                drive.followTrajectory(trajectoryForward);
                if (isStopRequested()) return;
                drive.followTrajectory(trajectoryBackward);
            }
        } finally {
            drive.setMotorPowers(0, 0);
        }
    }
}
