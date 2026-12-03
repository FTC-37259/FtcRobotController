/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * This OpMode illustrates the concept of driving a path based on time.
 * The code is structured as a LinearOpMode
 *
 * The code assumes that you do NOT have encoders on the wheels,
 *   otherwise you would use: RobotAutoDriveByEncoder;
 *
 *   The desired path in this example is:
 *   - Drive forward for 3 seconds
 *   - Spin right for 1.3 seconds
 *   - Drive Backward for 1 Second
 *
 *  The code is written in a simple form with no optimizations.
 *  However, there are several ways that this type of sequence could be streamlined,
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@Autonomous(name="Robot: BaconAutoShoot ;)", group="Robot")
//@Disabled
public class BaconAutoShoot extends LinearOpMode {

    /* Declare OpMode members. */
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;

    private DcMotor baconIntakeMotor = null;

    private DcMotor baconShooterMotor = null;
    private CRServo baconSliderServo = null;
    private Servo baconSpatulaServo = null;
    private DcMotor baconAscendingMotor = null;


    private double targetPollenPower = 0.70;
    private double targetNectarPower = 0.92;

    static final double     FORWARD_SPEED = 0.6;
    static final double     TURN_SPEED    = 0.5;

    @Override
    public void runOpMode() {
        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive");
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive");
        baconIntakeMotor = hardwareMap.get(DcMotor.class,"bacon_front_intake" );
        baconShooterMotor = hardwareMap.get(DcMotor.class,"bacon_shooter");
        baconSliderServo = hardwareMap.get(CRServo.class, "bacon_slider_servo");
        baconAscendingMotor = hardwareMap.get(DcMotor.class,"bacon_ascending_motor");
        baconSpatulaServo = hardwareMap.get(Servo.class, "bacon_spatula_servo");



        // To drive forward, most robots need the motor on one side to be reversed, because the axles point in opposite directions.
        // When run, this OpMode should start both motors driving forward. So adjust these two lines based on your first test drive.
        // Note: The settings here assume direct drive on left and right wheels.  Gear Reduction or 90 Deg drives may require direction flips
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);
        baconIntakeMotor.setDirection(DcMotor.Direction.REVERSE);
        baconShooterMotor.setDirection(DcMotor.Direction.FORWARD);
        baconAscendingMotor.setDirection(DcMotor.Direction.FORWARD);


        // Send telemetry message to signify robot waiting;
        telemetry.addData("Status", "Ready to run");    //
        telemetry.update();

        double frontRightPower;
        double frontLeftPower;
        double backLeftPower;
        double backRightPower;
        double baconIntakeMotorPower;
        double baconShooterMotorPower;
        double baconShooterMotorPowerChange;
        double baconAscendingPower;
        double baconSliderPower;
        double baconSpatulaPosition;

        // Wait for the game to start (driver presses START)
        waitForStart();

        runtime.reset();
        while (opModeIsActive()) {
            // Step through each leg of the path, ensuring that the OpMode has not been stopped along the way.


            //step 1 warmup shooter motor shooter on from sec 0 to 15
            if ((runtime.seconds() > 0) && (runtime.seconds() < 15)) {
                baconShooterMotorPower = 1;

            } else {
                baconShooterMotorPower = 0;
            }
            baconShooterMotor.setPower(baconShooterMotorPower);

            //step 2 bacon ascender from sec 2 til 15
            if ((runtime.seconds() > 2) && (runtime.seconds() < 15)) {
                baconAscendingPower = 1;
            } else {
                baconAscendingPower = 0;
            }
            baconAscendingMotor.setPower(baconAscendingPower);
            // // Step 3:  rpet for 4: spatula smack, reveres spatula from 3 til 15


            if (runtime.seconds() < 3) {
                baconSpatulaPosition = 0;
            } else if (runtime.seconds() < 3.5) {
                baconSpatulaPosition = 0.5;
            } else if (runtime.seconds() < 5) {
                baconSpatulaPosition = 0;
            } else if (runtime.seconds() < 5.5) {
                baconSpatulaPosition = 0.5;
            } else if (runtime.seconds() < 7) {
                baconSpatulaPosition = 0;
            } else if (runtime.seconds() < 7.5) {
                baconSpatulaPosition = 0.5;
            } else if (runtime.seconds() < 9) {
                baconSpatulaPosition = 0;
            } else if (runtime.seconds() < 9.5) {
                baconSpatulaPosition = 0.5;
            } else {
                baconSpatulaPosition = 0;
            }

            baconSpatulaServo.setPosition(baconSpatulaPosition);


            if ((runtime.seconds() > 15) && (runtime.seconds() < 15.2)) {

                frontLeftPower = FORWARD_SPEED;
                frontRightPower = FORWARD_SPEED;
                backLeftPower = FORWARD_SPEED;
                backRightPower = FORWARD_SPEED;

            } else {
                frontLeftPower = 0;
                frontRightPower = 0;
                backLeftPower = 0;
                backRightPower = 0;
            }
            frontLeftDrive.setPower(frontLeftPower);
            backLeftDrive.setPower(backLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backRightDrive.setPower(backRightPower);

            //after shooting ends (15) drive somewhere


            telemetry.addData("Path", "Complete");
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            //telemetry.addData("Intake ballintakething", "%4.2f", baconIntakeMotorPower);
            telemetry.addData("Shooter power", "%4.2f", baconShooterMotorPower);
            //telemetry.addData("Shooter power adjustment", "%4.2f", baconShooterMotorPowerChange);
            telemetry.addData("Ascender power", "%4.2f", baconAscendingPower);
            //telemetry.addData("Slider power", "%4.2f", baconSliderPower);
            telemetry.addData("Spatula position", "%4.2f", baconSpatulaPosition);
            telemetry.update();
        }
        frontLeftDrive.setPower(0);
        backLeftDrive.setPower(0);
        frontRightDrive.setPower(0);
        backRightDrive.setPower(0);


    }
}
