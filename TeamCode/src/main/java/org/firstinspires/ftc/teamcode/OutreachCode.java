package org.firstinspires.ftc.teamcode;


import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;


@TeleOp
public class OutreachCode extends OpMode {

    private DcMotor frontLeft, backLeft, frontRight, backRight;

    private DcMotor left_shoot, right_shoot, intake_motor;

    @Override
    public void init() {

        frontLeft = hardwareMap.get(DcMotor.class, "front_left");
        backLeft = hardwareMap.get(DcMotor.class, "back_left");
        frontRight = hardwareMap.get(DcMotor.class, "front_right");
        backRight = hardwareMap.get(DcMotor.class, "back_right");

        left_shoot = hardwareMap.get(DcMotor.class, "left_shoot");
        right_shoot = hardwareMap.get(DcMotor.class, "right_shoot");
        intake_motor = hardwareMap.get(DcMotor.class, "intake_motor");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        left_shoot.setDirection(DcMotor.Direction.REVERSE);
        right_shoot.setDirection(DcMotor.Direction.FORWARD);
        intake_motor.setDirection(DcMotor.Direction.FORWARD);

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {

        double axial = -gamepad1.left_stick_y;

        double lateral = 0.0;
        if (gamepad1.dpad_right) {
            lateral = -1.0;
        } else if (gamepad1.dpad_left) {
            lateral = 1.0;
        }

        double yaw = -gamepad1.left_stick_x;

        double deadzone = 0.05;
        axial = Math.abs(axial) > deadzone ? axial : 0.0;
        lateral = Math.abs(lateral) > deadzone ? lateral : 0.0;
        yaw = Math.abs(yaw) > deadzone ? yaw : 0.0;

        double frontLeftPower = axial + lateral + yaw;
        double backLeftPower = axial - lateral + yaw;
        double frontRightPower = axial - lateral - yaw;
        double backRightPower = axial + lateral - yaw;

        double max = Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        if (max > 1.0) {
            frontLeftPower /= max;
            backLeftPower /= max;
            frontRightPower /= max;
            backRightPower /= max;
        }

        double driveSpeed = 0.75;

        frontLeft.setPower(frontLeftPower * driveSpeed);
        backLeft.setPower(backLeftPower * driveSpeed);
        frontRight.setPower(frontRightPower * driveSpeed);
        backRight.setPower(backRightPower * driveSpeed);

        //shooter buttons
        if (gamepad2.left_trigger > 0.1) {
            double power = gamepad2.left_trigger;
            left_shoot.setPower(-power);
            right_shoot.setPower(power);
        } else if (gamepad2.right_trigger > 0.1) {
            double power = gamepad2.right_trigger * 0.85;
            left_shoot.setPower(power);
            right_shoot.setPower(-power);
        } else {
            left_shoot.setPower(0);
            right_shoot.setPower(0);
        }

        //intake buttons
        if (gamepad2.a) {
            intake_motor.setPower(1.0);
        } else if (gamepad2.b) {
            intake_motor.setPower(-0.8);
        } else if (gamepad2.x) {
            intake_motor.setPower(-0.45);
        } else {
            intake_motor.setPower(0.0);
        }

        //telemetry stuff
        telemetry.addData("Drive axial", axial);
        telemetry.addData("Drive lateral", lateral);
        telemetry.addData("Drive yaw", yaw);

        telemetry.addData("FL Power", frontLeftPower);
        telemetry.addData("BL Power", backLeftPower);
        telemetry.addData("FR Power", frontRightPower);
        telemetry.addData("BR Power", backRightPower);

        telemetry.update();
    }
}

