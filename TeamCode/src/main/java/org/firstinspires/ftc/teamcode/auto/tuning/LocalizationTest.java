package org.firstinspires.ftc.teamcode.auto.tuning;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.auto.roadrunner.SampleTankDrive;

/**
 * This is a simple teleop routine for testing localization. Drive the robot around like a normal
 * teleop routine and make sure the robot's estimated pose matches the robot's actual pose (slight
 * errors are not out of the ordinary, especially with sudden drive motions). The goal of this
 * exercise is to verify Pinpoint pod resolution, directions, and offsets.
 */
@TeleOp(group = "RR Tuning")
public class LocalizationTest extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        SampleTankDrive drive = new SampleTankDrive(hardwareMap, this::opModeIsActive);

        try {

            drive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

            waitForStart();
            if (isStopRequested()) return;

            while (!isStopRequested()) {
                drive.setWeightedDrivePower(
                        new Pose2d(
                                -gamepad1.left_stick_y,
                                0, // Tank drive cannot strafe.
                                -gamepad1.right_stick_x
                        )
                );

                drive.update();

                Pose2d poseEstimate = drive.getPoseEstimate();
                telemetry.addData("x", poseEstimate.getX());
                telemetry.addData("y", poseEstimate.getY());
                telemetry.addData("heading", poseEstimate.getHeading());
                telemetry.update();
            }
        } finally {
            drive.setMotorPowers(0, 0);
        }
    }
}
