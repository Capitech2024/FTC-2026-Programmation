package org.firstinspires.ftc.teamcode; //Informa qual pasta o arquivo está e tráz para o código todas as ferramentas 

// FIX 1: Import all necessary hardware classes
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx; // Import DcMotorEx
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "teleOPCAPITECH", group = "REV")
public class teleOPCAPITECH extends OpMode {

    // 1. HARDWARE DECLARATIONS
    private DcMotor frontRight, backRight, frontLeft, backLeft;
    private DcMotorEx Intake, Shooter, Shooter1, Indexer; // CORRECT: Use DcMotorEx for velocity features
    private HuskyLens huskylens;
    private CRServo Servo;
    private HuskyLensHandler cameraHandler;





    // 2. CONSTANTS (Ticks Per Revolution - TPR)
    private static final double SHOOTER_TPR = 28; // 20:1 UltraPlanetary
    private static final double TARGET_SHOOTER_RPM = -3000.0;
    private static final double RPM_TOLERANCE = 50.0; // +/- 50 RPM tolerance

    // 3. STATE VARIABLES
    private int shooterState = 0; // 0=OFF, 1=Speed A (0.8), 2=Speed B (0.7)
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




        // Map motors using DcMotorEx for velocity control on subsystems
        Intake = hardwareMap.get(DcMotorEx.class, "Intake");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Shooter1 = hardwareMap.get(DcMotorEx.class, "Shooter1");
        Indexer = hardwareMap.get(DcMotorEx.class, "Indexer");
        // Map drive motors using standard DcMotor (or DcMotorEx, if you prefer)
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");

        huskylens = hardwareMap.get(HuskyLens.class, "huskylens");

        // Set directions
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);


        // Set motors to run with encoders (essential for velocity control)
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // ... set all drive motors to RUN_USING_ENCODER ...
        Shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set zero power behavior
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);





        // ... set all drive motors to BRAKE ...
        // Verifica a comunicação

    }

    // --- START ---
    @Override
    public void start() {
    }

    // --- LOOP ---
    @Override
    public void loop() {

        cameraHandler.update();
        boolean tagDetectada = cameraHandler.isTagDetected();
        HuskyLens.Block[] tags = cameraHandler.getTags();
        

        // 2. (Optional) If you want to use the dimensions for motor control when a specific state is active:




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
                intakeState = 1; // SPEED_A
            }
        }
        else if (isLeftTriggerPressed && !wasLeftTriggerPressed) {
            if (intakeState == 2) {
                intakeState = 1; // SPEED_B
            }
        }
        else if (isBButtonPressed && !wasBButtonPressed) {
            if (shooterState == 1) {
                shooterState = 0; // SPEED_A
            }
        }


        // SERVO.
        if (isYButtonPressed) {
            Servo.setPower(1.0); }
            else {
                Servo.setPower(0);
            }
       

        // D. SHOOTER MOTOR POWER APPLICATION (Unified Control)
        if (isRightBumperPressed) {
            Shooter.setPower(-0.5); // Override: Reverse (Spit out)
            Shooter1.setPower(0.5); // Override: Reverse (Spit out)11
        }
        else if (shooterState == 1) {
            Shooter.setPower(0.5); // SPEED_A
            Shooter1.setPower(-0.5); // Override: Reverse (Spit out)
        }
        else if (shooterState == 2 && tagDetectada) {
            Shooter.setPower(0.8);

        }
        else {
            Shooter.setPower(0.0); // OFF
            Shooter1.setPower(0.0); // SPEED_B
        }


        // E. INTAKE MOTOR CONTROL (Simple)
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

//sabor
        if (isYButtonPressed) {
            Indexer.setPower(0.95);
        }
        else {
            Indexer.setPower(0);
        }


        // huskylens



        // F. UPDATE STATE VARIABLES
        wasBButtonPressed = isBButtonPressed;
        wasXButtonPressed = isXButtonPressed;
        wasRightTriggerPressed = isRightTriggerPressed;
        wasAButtonPressed = isAButtonPressed;
        wasYButtonPressed = isYButtonPressed;
        wasLeftTriggerPressed = isLeftTriggerPressed;
        wasLeftBumperPressed = isLeftBumperPressed;


        // G. ENCODER READINGS & CALCULATIONS
        double shooterVelocity_TPS = Shooter.getVelocity();
        double shooterRPM = (shooterVelocity_TPS / SHOOTER_TPR) * 60.0;
        
        boolean isShooterReady = (shooterRPM >= (TARGET_SHOOTER_RPM - RPM_TOLERANCE))
                                 && (shooterState != 0);

        String readyStatus = isShooterReady ? 
                             "**READY (" + (int)TARGET_SHOOTER_RPM + " RPM)**" : 
                             "Warming Up (" + (int)TARGET_SHOOTER_RPM + " RPM)";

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
        telemetry.addData("Target RPM", TARGET_SHOOTER_RPM);
        telemetry.addData("Current RPM", "%.0f", shooterRPM);

        telemetry.addData("--- SUBSYSTEMS ---", "");
        telemetry.addData("Shooter State (0/1/2)", shooterState);


        telemetry.update();
    }

    /**
     - Drives the robot with the given forward, strafe, and rotate values.
     */
    public void drive(double forward, double strafe, double rotate) {
        // Mecanum drive kinematics and power setting (code remains the same)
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
       
        frontLeft.setPower(frontLeftPower*VELOCIDADE_MAX);
        frontRight.setPower(frontRightPower*VELOCIDADE_MAX);
        backLeft.setPower(backLeftPower*VELOCIDADE_MAX);
        backRight.setPower(backRightPower*VELOCIDADE_MAX);
    }

}
