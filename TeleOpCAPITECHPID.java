package org.firstinspires.ftc.teamcode; 

// Hardware imports
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime; // Required for PID deltaTime
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "teleOPCAPITECHPID", group = "REV")
public class teleOPCAPITECHPID extends OpMode {

    // 1. HARDWARE DECLARATIONS
    private DcMotor frontRight, backRight, frontLeft, backLeft;
    private DcMotorEx Intake, Shooter, Shooter1, Indexer;
    private HuskyLens huskylens;
    private CRServo Servo;
    private HuskyLensHandler cameraHandler;

    // 2. CONSTANTS (Ticks Per Revolution - TPR)
    private static final double SHOOTER_TPR = 28; // 20:1 UltraPlanetary
    private static final double TARGET_SHOOTER_RPM = 3000.0;
    private static final double RPM_TOLERANCE = 50.0; // +/- 50 RPM tolerance

    // --- PID CONSTANTS & VARIABLES FOR SHOOTER ---
    public static double shooterKp = 0.1; // Tune these values on your robot
    public static double shooterKi = 0.01;
    public static double shooterKd = 0.01;

    private double shooterIntegralSum = 0;
    private double shooterLastError = 0;
    private ElapsedTime shooterTimer = new ElapsedTime();

    // 3. STATE VARIABLES
    private int shooterState = 0; // 0=OFF, 1=Speed A, 2=Speed B
    private int intakeState = 0;
    private boolean wasLeftTriggerPressed = false;
    private boolean wasRightTriggerPressed = false;
    private boolean wasAButtonPressed = false;
    private boolean wasBButtonPressed = false;
    private boolean wasXButtonPressed = false;
    private boolean wasYButtonPressed = false;
    private boolean wasLeftBumperPressed = false;
    

    // --- INIT ---
    @Override
    public void init() {

        huskylens = hardwareMap.get(HuskyLens.class, "huskylens");
        cameraHandler = new HuskyLensHandler(huskylens);

        Servo = hardwareMap.get(CRServo.class, "Servo");

        // Map motors using DcMotorEx
        Intake = hardwareMap.get(DcMotorEx.class, "Intake");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Shooter1 = hardwareMap.get(DcMotorEx.class, "Shooter1");
        Indexer = hardwareMap.get(DcMotorEx.class, "Indexer");
        
        // Map drive motors
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");

        // Set directions
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        // Set drive motors to RUN_USING_ENCODER
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set Shooters to RUN_WITHOUT_ENCODER for custom PID power control
        Shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Shooter1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Set zero power behavior
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        shooterTimer.reset();
    }

    // --- START ---
    @Override
    public void start() {
        shooterTimer.reset();
    }

    // --- LOOP ---
    @Override
    public void loop() {

        cameraHandler.update();
        boolean tagDetectada = cameraHandler.isTagDetected();
        HuskyLens.Block[] tags = cameraHandler.getTags();

        // A. DRIVE TRAIN CONTROL
        final double DEADBAND_THRESHOLD = 0.05;
        double robotForward = gamepad1.left_stick_y;
        double robotStrafe = -gamepad1.left_stick_x;
        double robotRotate = -gamepad1.right_stick_x;

        if (Math.abs(robotForward) < DEADBAND_THRESHOLD) { robotForward = 0.0; }
        if (Math.abs(robotStrafe) < DEADBAND_THRESHOLD) { robotStrafe = 0.0; }
        if (Math.abs(robotRotate) < DEADBAND_THRESHOLD) { robotRotate = 0.0; }

        drive(robotForward, robotStrafe, robotRotate);

        // B. INPUTS & EDGE DETECTION
        boolean isLeftBumperPressed = gamepad1.left_bumper;
        boolean isLeftTriggerPressed = gamepad1.left_trigger > 0.2;
        boolean isRightTriggerPressed = gamepad1.right_trigger > 0.2;
        boolean isAButtonPressed = gamepad1.a;
        boolean isRightBumperPressed = gamepad1.right_bumper;
        boolean isBButtonPressed = gamepad1.b;
        boolean isXButtonPressed = gamepad1.x;
        boolean isYButtonPressed = gamepad1.y;

        // C. SHOOTER STATE TRANSITION LOGIC
        if (isAButtonPressed && !wasAButtonPressed) {
            shooterState = 0; // OFF
        }
        else if (isRightTriggerPressed && !wasRightTriggerPressed) {
            if (shooterState == 0) {
                shooterState = 1; // SPEED_A
            }
        }
        else if (isBButtonPressed && !wasBButtonPressed) {
            if (shooterState == 1) {
                shooterState = 2; // SPEED_B
            }
        }

        if (isLeftTriggerPressed && !wasLeftTriggerPressed) {
            intakeState = 0; // OFF
        }
        else if (isLeftBumperPressed && !wasLeftBumperPressed) {
            if (intakeState == 0) {
                intakeState = 1; // ON
            }
        }

        // SERVO CONTROL
        if (gamepad1.x) {
            Servo.setPower(1); 
        } else {
            Servo.setPower(-1);
        }

        // D. SHOOTER VELOCITY CALCULATIONS & PID APPLICATION
        double shooterVelocity_TPS = Shooter.getVelocity();
        double shooterRPM = (shooterVelocity_TPS / SHOOTER_TPR) * 60.0;

        double targetRPM = 0.0;

        if (isRightBumperPressed) {
            // Manual Override: Reverse / Spit out
            Shooter.setPower(-0.5);
            Shooter1.setPower(0.6);
            shooterIntegralSum = 0; // Reset integral term during override
        }
        else if (shooterState == 1) {
            targetRPM = 3000; // Example target for Speed A
            double pidPower = calculatePID(targetRPM, shooterRPM);
            Shooter.setPower(pidPower);
            Shooter1.setPower(-pidPower); // Adjust sign if Shooter1 spins opposite direction
        }
        else if (shooterState == 2 && tagDetectada) {
            targetRPM = TARGET_SHOOTER_RPM; // -3000.0 RPM
            double pidPower = calculatePID(targetRPM, shooterRPM);
            Shooter.setPower(pidPower);
            Shooter1.setPower(-pidPower);
        }
        else {
            targetRPM = 0.0;
            Shooter.setPower(0.0);
            Shooter1.setPower(0.0);
            shooterIntegralSum = 0; // Reset integral term when off
        }

        // E. INTAKE MOTOR CONTROL
        if (isLeftTriggerPressed) {
            Intake.setPower(-0.85);
        }
        else if (intakeState == 0) {
            Intake.setPower(0.0);
        }
        else if (intakeState == 1) {
            Intake.setPower(0.85);
        }
        else {
            Intake.setPower(0.0);
        }

        // INDEXER CONTROL
        if (isYButtonPressed) {
            Indexer.setPower(0.95);
        }
        else {
            Indexer.setPower(0);
        }

        // F. UPDATE STATE VARIABLES
        wasBButtonPressed = isBButtonPressed;
        wasXButtonPressed = isXButtonPressed;
        wasRightTriggerPressed = isRightTriggerPressed;
        wasAButtonPressed = isAButtonPressed;
        wasYButtonPressed = isYButtonPressed;
        wasLeftTriggerPressed = isLeftTriggerPressed;
        wasLeftBumperPressed = isLeftBumperPressed;

        boolean isShooterReady = (Math.abs(shooterRPM) >= (Math.abs(targetRPM) - RPM_TOLERANCE))
                                 && (shooterState != 0) && (targetRPM != 0);

        String readyStatus = isShooterReady ? 
                             "**READY (" + (int)targetRPM + " RPM)**" : 
                             "Warming Up (" + (int)shooterRPM + " / " + (int)targetRPM + " RPM)";

        // --- TELEMETRY DISPLAY ---
        telemetry.addData("--- HUSKY LENS ---", "");
        telemetry.addData("Tag Detected", tagDetectada);
        if (tagDetectada) {
            for (int i = 0; i < tags.length; i++) {
                telemetry.addData("Tag ID " + tags[i].id, 
                                  "Width: " + tags[i].width + " | Height: " + tags[i].height);
            }
        }

        telemetry.addData("--- SHOOTER STATUS ---", "");
        telemetry.addData("Shooter Status", readyStatus); 
        telemetry.addData("Target RPM", targetRPM);
        telemetry.addData("Current RPM", "%.0f", shooterRPM);
        telemetry.addData("PID Kp/Ki/Kd", shooterKp + "/" + shooterKi + "/" + shooterKd);

        telemetry.addData("--- SUBSYSTEMS ---", "");
        telemetry.addData("Shooter State (0/1/2)", shooterState);

        telemetry.update();
    }

    /**
     * Custom PID Calculation Method for Velocity
     */
   public double calculatePID(double reference, double state) {
    double error = reference - state;
    double deltaTime = shooterTimer.seconds();
    shooterTimer.reset();

    if (deltaTime == 0.0) {
        return 0.0;
    }

    // Accumulate integral with anti-windup clamping
    shooterIntegralSum += error * deltaTime;
    shooterIntegralSum = Range.clip(shooterIntegralSum, -1.0, 1.0); // Prevent windup

    double derivative = (error - shooterLastError) / deltaTime;
    shooterLastError = error;

    double output = (error * shooterKp) + (shooterIntegralSum * shooterKi) + (derivative * shooterKd);
    
    // Clamp final motor power between -1.0 and 1.0
    return Range.clip(output, -1.0, 1.0);
}

    /**
     * Drives the robot with the given forward, strafe, and rotate values.
     */
    public void drive(double forward, double strafe, double rotate) {
        final double VELOCIDADE_MAX = 0.9;
        double frontLeftPower = forward + strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backLeftPower = forward - strafe + rotate;
        double backRightPower = forward + strafe - rotate;

        double max = Math.abs(frontLeftPower);
        max = Math.max(max, Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > 0.95) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }
       
        frontLeft.setPower(frontLeftPower * VELOCIDADE_MAX);
        frontRight.setPower(frontRightPower * VELOCIDADE_MAX);
        backLeft.setPower(backLeftPower * VELOCIDADE_MAX);
        backRight.setPower(backRightPower * VELOCIDADE_MAX);
    }
}
