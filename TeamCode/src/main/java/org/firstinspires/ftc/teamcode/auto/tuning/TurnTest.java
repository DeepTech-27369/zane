package org.firstinspires.ftc.teamcode.auto.tuning;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.auto.roadrunner.SampleTankDrive;

/*
 * This is a simple routine to test turning capabilities.
 */
@Config
@Autonomous(group = "RR Tuning")
public class TurnTest extends LinearOpMode {
    public static double ANGLE = 22.5; // deg

    @Override
    public void runOpMode() throws InterruptedException {
        SampleTankDrive drive = new SampleTankDrive(hardwareMap, this::opModeIsActive);

        try {

            waitForStart();

            if (isStopRequested()) return;

            drive.turn(Math.toRadians(ANGLE));
        } finally {
            drive.setMotorPowers(0, 0);
        }
    }
}
