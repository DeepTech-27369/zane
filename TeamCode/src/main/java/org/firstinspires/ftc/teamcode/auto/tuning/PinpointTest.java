package org.firstinspires.ftc.teamcode.auto.tuning;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.auto.roadrunner.PinpointConstants;

/** Sensor-only test: push the robot by hand; this OpMode never powers any motor. */
@TeleOp(name = "Pinpoint Test", group = "RR Tuning")
public class PinpointTest extends OpMode {
    private GoBildaPinpointDriver pinpoint;
    private boolean lastA;

    @Override
    public void init() {
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, PinpointConstants.HARDWARE_NAME);
        PinpointConstants.configure(pinpoint);
        pinpoint.resetPosAndIMU();
    }

    @Override
    public void init_loop() {
        showReadings();
    }

    @Override
    public void loop() {
        if (gamepad1.a && !lastA) {
            pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.RADIANS, 0));
        }
        lastA = gamepad1.a;
        showReadings();
    }

    private void showReadings() {
        pinpoint.update();
        telemetry.addLine("Keep still during Init. Push by hand after calibration. A = zero pose.");
        telemetry.addLine("Forward must increase X; left must increase Y; CCW must increase heading.");
        telemetry.addData("Status", pinpoint.getDeviceStatus());
        telemetry.addData("Pod preset", PinpointConstants.POD_TYPE);
        telemetry.addData("X (in)", pinpoint.getPosX(DistanceUnit.INCH));
        telemetry.addData("Y (in)", pinpoint.getPosY(DistanceUnit.INCH));
        telemetry.addData("Heading (deg)", pinpoint.getHeading(AngleUnit.DEGREES));
        telemetry.addData("X pod encoder", pinpoint.getEncoderX());
        telemetry.addData("Y pod encoder", pinpoint.getEncoderY());
        telemetry.addData("Forward pod sideways offset (in)", pinpoint.getXOffset(DistanceUnit.INCH));
        telemetry.addData("Sideways pod forward offset (in)", pinpoint.getYOffset(DistanceUnit.INCH));
        if (Double.isNaN(PinpointConstants.X_POD_OFFSET_INCHES)
                || Double.isNaN(PinpointConstants.Y_POD_OFFSET_INCHES)) {
            telemetry.addLine("Offsets are unmeasured in code; using the values stored on Pinpoint.");
        }
        telemetry.update();
    }
}
