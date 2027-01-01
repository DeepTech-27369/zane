package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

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
 *     Right stick X  = spin in place (works in tandem with left stick to turn)
 *     Hold left bumper  = slow mode (precise driving)
 *     Hold A         = open small pollen gate (only when shooters are at speed)
 *     Hold B         = open big nectar gate (only when shooters are at speed)
 *   Gamepad 1 or Gamepad 2 (operator) Note: everything is currently on gamepad 1 and some
 *   functions are being transported to gamepad 2
 *     Right trigger  = intake in
 *     Left trigger   = intake out
 *     Right bumper   = toggle shooters
 *
 * If the robot drives backwards or spins when the left stick is pushed forward,
 * flip the directions in the "Motor directions" section below.
 */
@TeleOp(name = "Tank Drive", group = "TeleOp")
public class TankDrive extends LinearOpMode {

    // Max drive speed in slow mode (0.0 - 1.0)
    static final double SLOW_MODE_SPEED = 0.4;
    // Max intake speed (0.0 - 1.0)
    static final double INTAKE_MAX = 1.0;
    // Stick values smaller than this are ignored so the robot doesn't creep
    static final double DEADZONE = 0.05;

    // Servo positions (found with the gamepad 2 trim test)
    static final double SMALL_CLOSED = 0.78;
    static final double SMALL_OPEN = 0.65;
    static final double BIG_CLOSED = 0.025;
    static final double BIG_OPEN = 0.175;
    // static final double STEP = 0.025;
    static final double INTAKE_SPD = 1.0;
    // min rpm that gates can open at
    static final double SHOOT_RPM = 2000;
    // the shooter boost after gate is open
    static final double BOOST_RPM = 150;
    // power added per RPM the shooters are below the boost target
    static final double BOOST_ADD = 0.0005;
    // how long the boost lasts after a gate opens (ms)
    static final double BOOST_TIME = 150;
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
        Servo small_pollen = hardwareMap.get(Servo.class, "small");
        Servo big_nectar = hardwareMap.get(Servo.class, "big");
        Servo gate = hardwareMap.get(Servo.class, "gate");
        // Motor directions: the two motors face opposite ways, so reverse the left one.
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shootMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shootMotor2.setDirection(DcMotorSimple.Direction.REVERSE);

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
        double shootgear = 0.65;
        boolean pollenOpen = false, nectarOpen = false;
        ElapsedTime boostTimer = new ElapsedTime();
        double boostTargetRpm = 0.0;
        // Trims added to the servo positions, adjusted with gamepad 2's dpad:
        //   up/down = small pollen, right/left = big nectar
        // double pollenTrim = 0.0;
        // double nectarTrim = 0.0;
        // boolean lastG2Up = false, lastG2Down = false, lastG2Left = false, lastG2Right = false;
        // closed servo positions (the servos are very bad about their angle so to check
        // we need to use a range)
        small_pollen.setPosition(SMALL_CLOSED);
        big_nectar.setPosition(BIG_CLOSED);
        telemetry.addLine("Ready. Press START.");
        telemetry.update();


        waitForStart();

        while (opModeIsActive()) {

            double leftPower;
            double rightPower;
            leftPower = gamepad1.left_stick_y - gamepad1.right_stick_x;
            rightPower = gamepad1.left_stick_y + gamepad1.right_stick_x;
//          The robot is incredibly fast so to make it easier to assume shooting position
//          we have added a slow mode when a bumper is held (it uses a percentage constant declared earlier)
            if (gamepad1.left_bumper) {
                leftPower *= SLOW_MODE_SPEED;
                rightPower *= SLOW_MODE_SPEED;
            }

            backLeftMotor.setPower(leftPower);
            backRightMotor.setPower(rightPower);
            frontLeftMotor.setPower(leftPower);
            frontRightMotor.setPower(rightPower);
            // ----- Intake -----
            double intakeIn = INTAKE_SPD*(Math.max(gamepad1.right_trigger, gamepad2.right_trigger));
            double intakeOut = INTAKE_SPD*(Math.max(gamepad1.left_trigger, gamepad2.left_trigger));
            double intakePower = (intakeIn - intakeOut) * INTAKE_MAX;
            intakeMotor.setPower(intakePower);
            boolean currentRightBumper = gamepad1.right_bumper;
            boolean currentdpadtouch = gamepad1.dpad_up || gamepad1.dpad_down;

            // Only toggle on the exact frame the button changes from unpressed to pressed
            if (currentRightBumper && !lastRightBumper) {
                shooterState = !shooterState;
            }

            // Saves the current bumper state for the next tick
            lastRightBumper = currentRightBumper;
            double currentRpm1 = (shootMotor.getVelocity() / TICKS_PER_REV) * 60.00;
            double currentRpm2 = (shootMotor2.getVelocity() / TICKS_PER_REV) * 60.00;
            // stores the current rpm of the shooters for checking later
            // Uses the state to toggle the shooter
            //motors get fast enough then servos open and the balls go into shooters
            // moves servo 1 step at a time(configurable w STEP variable
            // (the actual setPosition happens below, after the speed check, as position + trim)
        /*
            if (gamepad2.dpad_up && !lastG2Up) pollenTrim += STEP;
            if (gamepad2.dpad_down && !lastG2Down) pollenTrim -= STEP;
            if (gamepad2.dpad_right && !lastG2Right) nectarTrim += STEP;
            if (gamepad2.dpad_left && !lastG2Left) nectarTrim -= STEP;
            lastG2Up = gamepad2.dpad_up;
            lastG2Down = gamepad2.dpad_down;
            lastG2Right = gamepad2.dpad_right;
            lastG2Left = gamepad2.dpad_left;
        */

            // Gates (gamepad 1): open while held, but only once both shooters are at speed
            //   A = small pollen, B = big nectar
            // abs() so a reversed motor reporting negative velocity still counts
            boolean atSpeed = Math.abs(currentRpm1) >= SHOOT_RPM && Math.abs(currentRpm2) >= SHOOT_RPM;
            // Once a gate is open it stays open while the button is held, even if the RPM dips
            // when a ball hits the shooter (otherwise the gate would slam shut mid-shot)
            boolean wasPollenOpen = pollenOpen, wasNectarOpen = nectarOpen;
            pollenOpen = gamepad1.a && shooterState && (atSpeed || pollenOpen);
            nectarOpen = gamepad1.b && shooterState && (atSpeed || nectarOpen);
            // a gate just opened -> start a short boost
            double avgRpm = (Math.abs(currentRpm1) + Math.abs(currentRpm2)) / 2.0;
            if ((pollenOpen && !wasPollenOpen) || (nectarOpen && !wasNectarOpen)) {
                boostTimer.reset();
                boostTargetRpm = avgRpm + BOOST_RPM;
            }
            boolean boosting = (pollenOpen || nectarOpen) && boostTimer.milliseconds() < BOOST_TIME;
            small_pollen.setPosition(pollenOpen ? SMALL_OPEN : SMALL_CLOSED);
            big_nectar.setPosition(nectarOpen ? BIG_OPEN : BIG_CLOSED);

            if (shooterState) {
                double shootPwr = shootgear;
                // quick boost right after a gate opens, then straight back to the normal gear
                if (boosting) {
                    // push harder the further the shooters are below the boost target
                    double rpmShort = Math.max(0.0, boostTargetRpm - avgRpm);
                    shootPwr = Math.min(1.0, shootgear + BOOST_ADD * rpmShort);
                }
                shootMotor.setPower(shootPwr);
                shootMotor2.setPower(shootPwr);
            }
            // servo trim testing (disabled):
            // small_pollen.setPosition(Math.max(0.0, Math.min(1.0, pollenPos + pollenTrim)));
            // big_nectar.setPosition(Math.max(0.0, Math.min(1.0, nectarPos + nectarTrim)));
            if (!shooterState) {
                shootMotor.setPower(0.0);
                shootMotor2.setPower(0.0);
            }
            // gear changing to manipulate Shooter Power to avoid overshooting/undershooting
            if (currentdpadtouch && !lastdpadtouch) {
                gearshiftstate = !gearshiftstate;
                if (gamepad1.dpad_up && shootgear < 1.0 && gearshiftstate) {
                    shootgear = shootgear + 0.01;
                }
                if (gamepad1.dpad_down && shootgear > 0.0 && gearshiftstate) {
                    shootgear = shootgear - 0.01;
                }
            }
            lastdpadtouch = currentdpadtouch;
//            if (gamepad1.a) {
//                if (small_pollen.getPosition() <= 0.71 && small_pollen.getPosition() >= 0.69){
//                    small_pollen.setPosition(0.2);
//                    big_nectar.setPosition(0.7);
//                }
//            }
            // ----- Telemetry -----
            telemetry.addData("Mode", gamepad1.left_bumper ? "SLOW" : "NORMAL");
            telemetry.addData("Mode", gamepad1.right_bumper ? "ON" : "OFF");
            telemetry.addData("Mode", shooterState ? "ON" : "OFF");
            telemetry.addData("Right wheels power", "%.2f", rightPower);
            telemetry.addData("Left wheels power", "%.2f", leftPower);
            telemetry.addData("Intake power", "%.2f", intakePower);
            telemetry.addData("Shooters' gear", "%.2f", shootgear);
            telemetry.addData("Shooter1 rpm", "%.2f", currentRpm1);
            telemetry.addData("Shooter2 rpm", "%.2f", currentRpm2);
            telemetry.addData("Shooters at speed?", atSpeed ? "YES - gates ready" : "no");
            telemetry.addData("Shooter boost", boosting ? String.format("ON -> %.0f rpm", boostTargetRpm) : "off");
            telemetry.addData("pollen servo within range?", small_pollen.getPosition() <= 0.71 && small_pollen.getPosition() >= 0.69 ? "Yes" : "No");
            telemetry.addData("Small servo°", "%.2f", small_pollen.getPosition());
          //telemetry.addData("Pollen trim (g2 dpad up/down)", "%+.2f", pollenTrim);
          //telemetry.addData("Nectar trim (g2 dpad right/left)", "%+.2f", nectarTrim);
            telemetry.addData("Nectar servo within range?", big_nectar.getPosition() <= 0.71 && big_nectar.getPosition() >= 0.69 ? "Yes" : "No");
            telemetry.addData("Big servo°", "%.4f", big_nectar.getPosition());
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
