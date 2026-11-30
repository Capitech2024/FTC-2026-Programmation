package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name = "Autonomo2", group = "REV")
public class Autonomo2 extends LinearOpMode {

    private IMU imu;
    private DcMotor frontRight;
    private DcMotor backRight;
    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotorEx Shooter;
    private DcMotorEx Shooter1;
    private DcMotorEx Intake;
    private DcMotorEx Indexer;
// Constantes de Ticks por Revolução (TPR)
    private static final double SHOOTER_TPR = 28.0;     //1:1 UltraPlanetary

    @Override
    public void runOpMode() {

        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        Shooter1 = hardwareMap.get(DcMotorEx.class, "Shooter1");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Intake = hardwareMap.get(DcMotorEx.class, "Intake");
        Indexer = hardwareMap.get(DcMotorEx.class, "Indexer");
        imu = hardwareMap.get(IMU.class, "imu");


        RevHubOrientationOnRobot.LogoFacingDirection logo = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usb = RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(logo, usb);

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


        double maxPower = 1.0;

        imu.initialize(new IMU.Parameters(orientation));


        telemetry.addData("Status", "Pronto para iniciar");
        telemetry.update();
         imu.resetYaw();

        while (opModeIsActive()); {
            double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            
            double shooterRPM = (Shooter.getVelocity() / SHOOTER_TPR) * 60.0;
            double shooter1RPM = (Shooter1.getVelocity() / SHOOTER_TPR) * 60.0;

            telemetry.addData("Angulo do Giroscópio", "%.2f graus", heading);
            telemetry.addData("Shooter RPM", "%.0f", shooterRPM);
            telemetry.addData("Shooter1 RPM", "%.0f", shooter1RPM);
            telemetry.update();
        }

        // -- INIT --
        waitForStart();
        if (opModeIsActive()) {

            // Prepara os motores de shooter e shooter 1 (para velocidade de lançamento)
            frontRight.setPower(0);
            backRight.setPower(-0);
            frontLeft.setPower(-0);
            backLeft.setPower(0);
            Shooter.setPower(0);
            Shooter1.setPower(-0);
            Indexer.setPower(0);
            sleep(1600);
            
            // Robô anda para frente
            frontRight.setPower(-0.4);
            backRight.setPower(-0.4);
            frontLeft.setPower(-0.4);
            backLeft.setPower(-0.4);
            sleep(250);
            
            // Robô para, e liga o shoooter
            frontRight.setPower(-0);
            backRight.setPower(-0);
            frontLeft.setPower(-0);
            backLeft.setPower(-0);
            Shooter.setPower(0.49);
            Shooter1.setPower(-0.55);
            sleep(4000);
            
            // O robô faz o disparo dos póllens
            Indexer.setVelocity(1200); //disparo do primeiro polen
            sleep(1000);

            Indexer.setVelocity(0);
            sleep(1000);

            Indexer.setVelocity(1200); //disparo do segundo polen
            sleep(1200);

            Indexer.setVelocity(0);
            sleep(1000);
            
           Indexer.setVelocity(1200);//disparo do terceiro polen
            sleep(1200);

            Indexer.setVelocity(0);
            sleep(1000);
            
            Indexer.setPower(0.9); //disparo do quarto polen
            sleep(1200);

            Shooter.setPower(0.0);
            Shooter1.setPower(0.0);
            Indexer.setPower(0.0);
            frontRight.setPower(-0.4);
            backRight.setPower(0.4);
            frontLeft.setPower(0.4);
            backLeft.setPower(-0.4);
            sleep(1400);
            
            frontRight.setPower(-0.4);
            backRight.setPower(-0.4);
            frontLeft.setPower(-0.4);
            backLeft.setPower(-0.4);
            sleep(500);
            
            

            // Robo para 
            frontRight.setPower(-0);
            backRight.setPower(-0);
            frontLeft.setPower(-0);
            backLeft.setPower(-0);
            sleep(100);
            
             imu.resetYaw();

        while (opModeIsActive()); {
            double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            
            double shooterRPM = (Shooter.getVelocity() / SHOOTER_TPR) * 60.0;
            double shooter1RPM = (Shooter1.getVelocity() / SHOOTER_TPR) * 60.0;

            telemetry.addData("Angulo do Giroscópio", "%.2f graus", heading);
            telemetry.addData("Shooter RPM", "%.0f", shooterRPM);
            telemetry.addData("Shooter1 RPM", "%.0f", shooter1RPM);
            telemetry.update();
        }
            // Fim do modo autônomo
        }
    }
}
