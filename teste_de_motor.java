package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "teste_de_motor", group = "REV")
public class teste_de_motor extends LinearOpMode {

    private static final double SHOOTER_TPR = 28;
    private static final double SHOOTER1_TPR = 28;
    
    // Standard REV GoBILDA / Modern Robotics / HD Hex encoder ticks per rotation examples:
    // Change this value depending on your exact drive motors (e.g., 537.7 for 40:1, 384.5 for 20:1, etc.)
    private static final double DRIVE_TPR = 537.7; 
    
    private static final double TARGET_SHOOTER_RPM = 3000.0;
    private static final double TARGET_SHOOTER1_RPM = 3000.0;
    private static final double RPM_TOLERANCE = 50.0;
    
    // Target rotations for drive motors
    private static final double TARGET_DRIVE_ROTATIONS = 10.0;

    private IMU imu;
    private DcMotorEx Shooter, Shooter1;
    private DcMotorEx frontLeft, frontRight, backLeft, backRight;

    @Override
    public void runOpMode() {
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Shooter1 = hardwareMap.get(DcMotorEx.class, "Shooter1");
        imu = hardwareMap.get(IMU.class, "imu");
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");

        // Zero power behavior
        Shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Run modes
        Shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Shooter1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP,RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize(new IMU.Parameters(orientation));

        telemetry.addData("Status", "Pronto para iniciar");
        telemetry.update();

        waitForStart();
        imu.resetYaw();

        // Calculate target ticks for 10 motor rotations
        int targetTicks = (int) (TARGET_DRIVE_ROTATIONS * DRIVE_TPR);

        // Set target positions for drive motors
        frontLeft.setTargetPosition(targetTicks);
        frontRight.setTargetPosition(targetTicks);
        backLeft.setTargetPosition(targetTicks);
        backRight.setTargetPosition(targetTicks);

        // Switch drive motors to RUN_TO_POSITION mode
        frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        // Start the shooters and set drive motor power
        Shooter1.setPower(-0.6);
        Shooter.setPower(-0.6);
        
        double drivePower = 0.5;
        frontLeft.setPower(drivePower);
        frontRight.setPower(drivePower);
        backLeft.setPower(drivePower);
        backRight.setPower(drivePower);

        // Loop while op mode is active and drive motors are still busy reaching their 10 rotations
        while (opModeIsActive() && (frontLeft.isBusy() || frontRight.isBusy() || backLeft.isBusy() || backRight.isBusy())) {
            // Shooter telemetry calculations
            double shooterRPM  = Math.abs(Shooter.getVelocity())  / SHOOTER_TPR  * 60.0;
            double shooter1RPM = Math.abs(Shooter1.getVelocity()) / SHOOTER1_TPR * 60.0;

            boolean shooterReady  = shooterRPM  >= TARGET_SHOOTER_RPM  - RPM_TOLERANCE;
            boolean shooter1Ready = shooter1RPM >= TARGET_SHOOTER1_RPM - RPM_TOLERANCE;

            // Drive motor telemetry calculations (RPM and current rotations completed)
            double frontLeftRPM  = (frontLeft.getVelocity() / DRIVE_TPR) * 60.0;
            double frontRightRPM = (frontRight.getVelocity() / DRIVE_TPR) * 60.0;
            double backLeftRPM   = (backLeft.getVelocity() / DRIVE_TPR) * 60.0;
            double backRightRPM  = (backRight.getVelocity() / DRIVE_TPR) * 60.0;

            double frontLeftRotations  = frontLeft.getCurrentPosition() / DRIVE_TPR;
            double frontRightRotations = frontRight.getCurrentPosition() / DRIVE_TPR;
            double backLeftRotations   = backLeft.getCurrentPosition() / DRIVE_TPR;
            double backRightRotations  = backRight.getCurrentPosition() / DRIVE_TPR;

            double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);

            // Shooter Telemetry
            telemetry.addData("Shooter status", shooterReady ? "READY" : "Warming up");
            telemetry.addData("Shooter RPM", "%.0f / %.0f", shooterRPM, TARGET_SHOOTER_RPM);
            telemetry.addData("Shooter ticks", Shooter.getCurrentPosition());

            telemetry.addData("Shooter1 status", shooter1Ready ? "READY" : "Warming up");
            telemetry.addData("Shooter1 RPM", "%.0f / %.0f", shooter1RPM, TARGET_SHOOTER1_RPM);
            telemetry.addData("Shooter1 ticks", Shooter1.getCurrentPosition());

            // Drive Motor Telemetry (matching format)
            telemetry.addData("---", "---");
            telemetry.addData("FrontLeft Rotations", "%.2f / %.1f", frontLeftRotations, TARGET_DRIVE_ROTATIONS);
            telemetry.addData("FrontLeft RPM", "%.0f", frontLeftRPM);
            telemetry.addData("FrontLeft ticks", frontLeft.getCurrentPosition());

            telemetry.addData("FrontRight Rotations", "%.2f / %.1f", frontRightRotations, TARGET_DRIVE_ROTATIONS);
            telemetry.addData("FrontRight RPM", "%.0f", frontRightRPM);
            telemetry.addData("FrontRight ticks", frontRight.getCurrentPosition());

            telemetry.addData("BackLeft Rotations", "%.2f / %.1f", backLeftRotations, TARGET_DRIVE_ROTATIONS);
            telemetry.addData("BackLeft RPM", "%.0f", backLeftRPM);
            telemetry.addData("BackLeft ticks", backLeft.getCurrentPosition());

            telemetry.addData("BackRight Rotations", "%.2f / %.1f", backRightRotations, TARGET_DRIVE_ROTATIONS);
            telemetry.addData("BackRight RPM", "%.0f", backRightRPM);
            telemetry.addData("BackRight ticks", backRight.getCurrentPosition());

            telemetry.addData("Yaw", "%.2f graus", heading);
            telemetry.update();   
        }

        // Stop all motors
        Shooter.setPower(0);
        Shooter1.setPower(0);
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }
}
