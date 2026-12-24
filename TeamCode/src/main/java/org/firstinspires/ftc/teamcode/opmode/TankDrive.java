package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * Tank Drive TeleOp
 *
 * Hardware:
 *   Control Hub motor port 0: "backRightMotor"
 *   Control Hub motor port 1: "backLeftMotor"
 *   Control Hub motor port 2: "intakeMotor"
 *
 * Controls:
 *   Gamepad 1 (driver)
 *     Left stick Y   = drive forward / backward
 *     Left stick X   = turn left / right while driving (curves)
 *     Right stick X  = spin in place (overrides the left stick while held)
 *     Hold left bumper  = slow mode (precise driving)
 *   Gamepad 1 or Gamepad 2 (operator)
 *     Right trigger  = intake in
 *     Left trigger   = intake out
 *
 * If the robot drives backwards or spins when the left stick is pushed forward,
 * flip the directions in the "Motor directions" section below.
 */
@TeleOp(name = "Tank Drive", group = "TeleOp")
public class TankDrive extends LinearOpMode {

    // Max drive speed in slow mode (0.0 - 1.0)
    static final double SLOW_MODE_SPEED = 0.4;
    // Max intake speed (0.0 - 1.0)
    static final double INTAKE_SPEED = 1.0;
    // Stick values smaller than this are ignored so the robot doesn't creep
    static final double DEADZONE = 0.05;

    private static final double TICKS_PER_REV = 28.0;
    //translation value for velocity -> RPM
    @Override
    public void runOpMode() {
        DcMotorEx backLeftMotor = hardwareMap.get(DcMotorEx.class, "left");
        DcMotorEx backRightMotor = hardwareMap.get(DcMotorEx.class, "right");
        DcMotorEx frontLeftMotor = hardwareMap.get(DcMotorEx.class, "left2");
        DcMotorEx frontRightMotor = hardwareMap.get(DcMotorEx.class, "right2");
        DcMotor intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        DcMotorEx shootMotor = hardwareMap.get(DcMotorEx.class, "shootMotor");
        DcMotorEx shootMotor2 = hardwareMap.get(DcMotorEx.class, "shootMotor2");
        Servo small = hardwareMap.get(Servo.class, "small");
        Servo big = hardwareMap.get(Servo.class, "big");
        // Motor directions: the two motors face opposite ways, so reverse the left one.
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shootMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        shootMotor2.setDirection(DcMotorSimple.Direction.FORWARD);

        DcMotor[] driveMotors = {backLeftMotor, backRightMotor, frontLeftMotor, frontRightMotor};
        for (DcMotor motor : driveMotors) {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            // BRAKE makes the robot stop quickly when you let go of the sticks
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        boolean shooterState = false;
        boolean lastRightBumper = false;
        boolean lastdpadtouch = false;
        boolean gearshiftstate = true;
        double shootgear = 1.0;
        big.setPosition(0.0);
        small.setPosition(0.2);
        big.setPosition(0.7);
        telemetry.addLine("Ready. Press START.");
        telemetry.update();


        waitForStart();

        while (opModeIsActive()) {
            // ----- Drive -----
            // Pushing a stick forward gives a negative Y value, so negate it.
//            double drive = applyDeadzone(-gamepad1.left_stick_y);
//            double turn = applyDeadzone(gamepad1.left_stick_x);
//            double spin = applyDeadzone(gamepad1.right_stick_x);

            double leftPower;
            double rightPower;
            leftPower = gamepad1.left_stick_y - gamepad1.right_stick_x;
            rightPower = gamepad1.left_stick_y + gamepad1.right_stick_x;
//            if (spin != 0) {
//                // Right stick: wheels go opposite ways so the robot turns in place
//                leftPower = spin;
//                rightPower = -spin;
//            } else {
//                // Left stick: forward/back plus turning
//                leftPower = drive + turn;
//                rightPower = drive - turn;
//                // Scale down so neither side goes past full power
//                double max = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
//                leftPower /= max;
//                rightPower /= max;
//            }

            if (gamepad1.left_bumper) {
                leftPower *= SLOW_MODE_SPEED;
                rightPower *= SLOW_MODE_SPEED;
            }

            backLeftMotor.setPower(leftPower);
            backRightMotor.setPower(rightPower);
            frontLeftMotor.setPower(leftPower);
            frontRightMotor.setPower(rightPower);
            // ----- Intake -----
            double intakeIn = 0.7*(Math.max(gamepad1.right_trigger, gamepad2.right_trigger));
            double intakeOut = 0.7*(Math.max(gamepad1.left_trigger, gamepad2.left_trigger));
            double intakePower = (intakeIn - intakeOut) * INTAKE_SPEED;
            intakeMotor.setPower(intakePower);
            boolean currentRightBumper = gamepad1.right_bumper;
            boolean currentdpadtouch = gamepad1.dpad_up || gamepad1.dpad_down;

            // 3. Only toggle on the exact frame the button changes from unpressed to pressed
            if (currentRightBumper && !lastRightBumper) {
                shooterState = !shooterState;
            }

            // 4. Save the current state for the next loop cycle
            lastRightBumper = currentRightBumper;
            double currentRpm1 = (shootMotor.getVelocity() / TICKS_PER_REV) * 60.00;
            double currentRpm2 = (shootMotor2.getVelocity() / TICKS_PER_REV) * 60.00;
            // stores the current rpm of the shooters for checking later
            // 5. Control your shooter motor/servo based on the state
            if (shooterState) {
                //change this to positive after testing
                shootMotor.setPower(-shootgear);
                shootMotor2.setPower(shootgear);
                if ((currentRpm1 >= 2000) && (currentRpm2 >= 2000)) {

                }
            }
            if (!shooterState) {
                shootMotor.setPower(0.0);
                shootMotor2.setPower(0.0);
            }

            if (currentdpadtouch && !lastdpadtouch) {
                gearshiftstate = !gearshiftstate;
                if (gamepad1.dpad_up && shootgear < 1.0 && gearshiftstate) {
                    shootgear = shootgear + 0.2;
                }
                if (gamepad1.dpad_down && shootgear > 0.0 && gearshiftstate) {
                    shootgear = shootgear - 0.2;
                }
            }
            lastdpadtouch = currentdpadtouch;
            if (gamepad1.a) {
                if (small.getPosition() == 0.2){
                    small.setPosition(0.7);
                    big.setPosition(0.0);
                }
            }
            // ----- Telemetry -----
            telemetry.addData("Mode", gamepad1.left_bumper ? "SLOW" : "NORMAL");
            telemetry.addData("Mode", gamepad1.right_bumper ? "ON" : "OFF");
            telemetry.addData("Mode", shooterState ? "ON" : "OFF");
            telemetry.addData("Left power", "%.2f", leftPower);
            telemetry.addData("Right power", "%.2f", rightPower);
            telemetry.addData("Intake power", "%.2f", intakePower);
            telemetry.addData("Shooter power", "%.2f", shootgear);
            telemetry.addData("Bobby?", small.getPosition() == 0.2 ? "Yes" : "No");
            telemetry.addData("Small servo°", "%.2f", small.getPosition());
            telemetry.addData("Bob?", big.getPosition() <= 0.71 && big.getPosition() >= 0.69 ? "Yes" : "No");
            telemetry.addData("Big servo°", "%.4f", big.getPosition());
            telemetry.update();
        }

        for (DcMotor motor : driveMotors) {
            motor.setPower(0);
        }
        intakeMotor.setPower(0);
    }

    private double applyDeadzone(double value) {
        return Math.abs(value) < DEADZONE ? 0 : value;
    }
}
