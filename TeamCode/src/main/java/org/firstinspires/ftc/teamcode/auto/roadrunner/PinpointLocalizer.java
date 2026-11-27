package org.firstinspires.ftc.teamcode.auto.roadrunner;

import androidx.annotation.NonNull;

import com.acmerobotics.roadrunner.geometry.Pose2d;
import com.acmerobotics.roadrunner.localization.Localizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

/** Road Runner 0.5 localizer using Pinpoint position, velocity, and internal IMU. */
public final class PinpointLocalizer implements Localizer {
    private final GoBildaPinpointDriver device;
    private Pose2d pose = new Pose2d();
    private Pose2d velocity = new Pose2d();

    public PinpointLocalizer(HardwareMap hardwareMap) {
        device = hardwareMap.get(GoBildaPinpointDriver.class, PinpointConstants.HARDWARE_NAME);
        PinpointConstants.configure(device);

        // Calibrate during Init while stationary, before setting any autonomous start pose.
        device.resetPosAndIMU();
        long deadline = System.nanoTime() + 2_000_000_000L;
        do {
            device.update();
            if (device.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
                setPoseEstimate(new Pose2d());
                return;
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Pinpoint initialization interrupted", e);
            }
        } while (System.nanoTime() < deadline);
        throw new IllegalStateException("Pinpoint not ready: " + device.getDeviceStatus()
                + ". Keep the robot still during Init; check both odometry pod cables.");
    }

    @NonNull
    @Override
    public Pose2d getPoseEstimate() {
        return pose;
    }

    @Override
    public void setPoseEstimate(@NonNull Pose2d poseEstimate) {
        device.setPosition(new Pose2D(DistanceUnit.INCH, poseEstimate.getX(),
                poseEstimate.getY(), AngleUnit.RADIANS, poseEstimate.getHeading()));
        pose = poseEstimate;
        velocity = new Pose2d();
    }

    @NonNull
    @Override
    public Pose2d getPoseVelocity() {
        return velocity;
    }

    @Override
    public void update() {
        device.update();
        if (device.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY) {
            throw new IllegalStateException("Pinpoint fault: " + device.getDeviceStatus());
        }
        Pose2D position = device.getPosition();
        pose = new Pose2d(position.getX(DistanceUnit.INCH), position.getY(DistanceUnit.INCH),
                position.getHeading(AngleUnit.RADIANS));
        velocity = new Pose2d(device.getVelX(DistanceUnit.INCH), device.getVelY(DistanceUnit.INCH),
                device.getHeadingVelocity(UnnormalizedAngleUnit.RADIANS));
        if (!Double.isFinite(pose.getX()) || !Double.isFinite(pose.getY())
                || !Double.isFinite(pose.getHeading()) || !Double.isFinite(velocity.getX())
                || !Double.isFinite(velocity.getY()) || !Double.isFinite(velocity.getHeading())) {
            throw new IllegalStateException("Pinpoint returned invalid position or velocity");
        }
    }
}
