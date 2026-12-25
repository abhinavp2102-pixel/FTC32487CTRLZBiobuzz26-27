//package org.firstinspires.ftc.teamcode.OpModes.Autonomous;
//
//
//import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
//
//
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.Servo;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//
//@Autonomous(name="Auton Basic", group="Autonomous")
//public class AutonBasic extends LinearOpMode {
//    private ElapsedTime timer;
//    private DcMotor leftFrontDrive = null;
//    private DcMotor rightFrontDrive = null;
//    private DcMotor leftBackDrive = null;
//    private DcMotor rightBackDrive = null;
//    private DcMotorEx shooter = null;
//    private DcMotor intake = null;
//    private DcMotor transfer = null;
//    private DcMotor feeder = null;
//    private Servo hoodServo = null;
//    private double velocity = 1545;
//    public Servo flowerRampServo = null;
//
//    @Override
//    public void runOpMode() {
//        timer = new ElapsedTime();
//        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
//        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
//        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
//        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
//        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
//        flowerRampServo = hardwareMap.get(Servo.class, "flower_ramp_servo");
//
//
//        intake = hardwareMap.get(DcMotor.class, "intake");
//        feeder = hardwareMap.get(DcMotor.class, "transfer_two");
//        transfer = hardwareMap.get(DcMotor.class, "transfer");
//
//
//        hoodServo = hardwareMap.get(Servo.class, "hood_servo");
//        hoodServo.setPosition(0.07);
//
//
//        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
//        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
//        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
//        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
//        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
//        feeder.setDirection(DcMotorSimple.Direction.FORWARD);
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
//
//
//        leftFrontDrive.setZeroPowerBehavior(BRAKE);
//        rightFrontDrive.setZeroPowerBehavior(BRAKE);
//        leftBackDrive.setZeroPowerBehavior(BRAKE);
//        rightBackDrive.setZeroPowerBehavior(BRAKE);
//
//
//        feeder.setZeroPowerBehavior(BRAKE);
//        intake.setZeroPowerBehavior(BRAKE);
//        transfer.setZeroPowerBehavior(BRAKE);
//
//
//        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
//        flowerRampServo.setPosition(0.42);
//
//
//        waitForStart();
//        timer.reset();
//        shooter.setVelocity(velocity);
//
//
//        while (opModeIsActive() && timer.seconds() < 7) {
//            idle();
//            telemetry.addLine("Waiting for Spin Up");
//            telemetry.update();
//        }
//        if (opModeIsActive()) {
//            intake.setPower(1);
//            transfer.setPower(1);
//            feeder.setPower(0.5);
//
//
//            timer.reset();
//            while(timer.seconds() < 7){
//                idle();
//            }
//            intake.setPower(0);
//            transfer.setPower(0);
//            feeder.setPower(0);
//
//
//            rightFrontDrive.setPower(-0.5);
//            leftBackDrive.setPower(-0.5);
//
//
//            timer.reset();
//            while(timer.seconds() < 6.3){
//                idle();
//            }
////            leftFrontDrive.setPower(-0.5);
////            rightFrontDrive.setPower(-0.5);
////            leftBackDrive.setPower(-0.5);
////            rightBackDrive.setPower(-0.5);
//
//
////            timer.reset();
////            while(timer.seconds() < 2){
////                idle();
////            }
//
//
//            leftFrontDrive.setPower(0);
//            rightFrontDrive.setPower(0);
//            leftBackDrive.setPower(0);
//            rightBackDrive.setPower(0);
//
//
//            shooter.setPower(0);
//        }
//    }
//}
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
