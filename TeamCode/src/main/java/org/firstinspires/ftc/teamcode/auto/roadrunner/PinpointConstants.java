package org.firstinspires.ftc.teamcode.auto.roadrunner;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/** Physical odometry settings; these are independent of the drive motor encoders. */
public final class PinpointConstants {
    private PinpointConstants() { }

    public static final String HARDWARE_NAME = "pinpoint";
    // Assumed 4-Bar based on the installed pods; confirm before tuning.
    public static final GoBildaPinpointDriver.GoBildaOdometryPods POD_TYPE =
            GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD;

    // Measure from the robot center to each pod's wheel contact point, in inches.
    // X offset: sideways location of FORWARD-rolling pod. Left positive, right negative.
    // Y offset: forward/back location of SIDEWAYS-rolling pod. Front positive, rear negative.
    // NaN preserves the offset already stored on the Pinpoint; it is NOT a measured value.
    public static final double X_POD_OFFSET_INCHES = Double.NaN;
    public static final double Y_POD_OFFSET_INCHES = -20.0 / 2.54; // Reported 20 cm behind center.

    // Check in PinpointTest: forward motion must increase X; left motion must increase Y.
    public static final GoBildaPinpointDriver.EncoderDirection X_DIRECTION =
            GoBildaPinpointDriver.EncoderDirection.FORWARD;
    public static final GoBildaPinpointDriver.EncoderDirection Y_DIRECTION =
            GoBildaPinpointDriver.EncoderDirection.FORWARD;

    /** Apply known pod settings while preserving unmeasured stored offsets. */
    public static void configure(GoBildaPinpointDriver device) {
        device.setEncoderResolution(POD_TYPE);
        device.setEncoderDirections(X_DIRECTION, Y_DIRECTION);
        double xOffset = Double.isNaN(X_POD_OFFSET_INCHES)
                ? device.getXOffset(DistanceUnit.INCH) : X_POD_OFFSET_INCHES;
        double yOffset = Double.isNaN(Y_POD_OFFSET_INCHES)
                ? device.getYOffset(DistanceUnit.INCH) : Y_POD_OFFSET_INCHES;
        device.setOffsets(xOffset, yOffset, DistanceUnit.INCH);

    }
}
