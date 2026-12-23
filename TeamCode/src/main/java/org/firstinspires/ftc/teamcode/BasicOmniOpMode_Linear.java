/* Copyright (c) 2021 FIRST. All rights reserved.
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

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.CRServo;


/*
 * This file contains an example of a Linear "OpMode".
 * An OpMode is a 'program' that runs in either the autonomous or the teleop period of an FTC match.
 * The names of OpModes appear on the menu of the FTC Driver Station.
 * When a selection is made from the menu, the corresponding OpMode is executed.
 *
 * This particular OpMode illustrates driving a 4-motor Omni-Directional (or Holonomic) robot.
 * This code will work with either a Mecanum-Drive or an X-Drive train.
 * Both of these drives are illustrated at https://gm0.org/en/latest/docs/robot-design/drivetrains/holonomic.html
 * Note that a Mecanum drive must display an X roller-pattern when viewed from above.
 *
 * Also note that it is critical to set the correct rotation direction for each motor.  See details below.
 *
 * Holonomic drives provide the ability for the robot to move in three axes (directions) simultaneously.
 * Each motion axis is controlled by one Joystick axis.
 *
 * 1) Axial:    Driving forward and backward               Left-joystick Forward/Backward
 * 2) Lateral:  Strafing right and left                     Left-joystick Right and Left
 * 3) Yaw:      Rotating Clockwise and counter clockwise    Right-joystick Right and Left
 *
 * This code is written assuming that the right-side motors need to be reversed for the robot to drive forward.
 * When you first test your robot, if it moves backward when you push the left stick forward, then you must flip
 * the direction of all 4 motors (see code below).
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@TeleOp(name="Basic: Omni Linear OpMode", group="Linear OpMode")
//@Disabled
public class BasicOmniOpMode_Linear extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors.
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;

    private DcMotor baconIntakeMotor = null;

    private DcMotorEx baconShooterMotor = null;
    private CRServo baconSliderServo = null;
    private CRServo baconSpatulaServo = null;
    private DcMotor baconAscendingMotor = null;


    // private double targetPollenPower = 0.70;
    // private double targetNectarPower = 0.92;
    private double targetPollenVelocity = 1520;
    private double targetNectarVelocity = 1620;

    // Default PIDF values taken from getting started guide
    // Make NEW_P larger to get the motor to recover faster
    public static final double NEW_P = 1.2;
    public static final double NEW_I = 0;
    public static final double NEW_D = 0;
    public static final double NEW_F = 12;

    @Override
    public void runOpMode() {

        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive");
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive");
        baconIntakeMotor = hardwareMap.get(DcMotor.class,"bacon_front_intake" );
        baconShooterMotor =(DcMotorEx)hardwareMap.get(DcMotor.class, "bacon_shooter");
        baconSliderServo = hardwareMap.get(CRServo.class, "bacon_slider_servo");
        baconAscendingMotor = hardwareMap.get(DcMotor.class,"bacon_ascending_motor");
        baconSpatulaServo = hardwareMap.get(CRServo.class, "bacon_spatula_servo");

        // ########################################################################################
        // !!!            IMPORTANT Drive Information. Test your motor directions.            !!!!!
        // ########################################################################################
        // Most robots need the motors on one side to be reversed to drive forward.
        // The motor reversals shown here are for a "direct drive" robot (the wheels turn the same direction as the motor shaft)
        // If your robot has additional gear reductions or uses a right-angled drive, it's important to ensure
        // that your motors are turning in the correct direction.  So, start out with the reversals here, BUT
        // when you first test your robot, push the left joystick forward and observe the direction the wheels turn.
        // Reverse the direction (flip FORWARD <-> REVERSE ) of any wheel that runs backward
        // Keep testing until ALL the wheels move the robot forward when you push the left joystick forward.
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);
        baconIntakeMotor.setDirection(DcMotor.Direction.REVERSE);
        baconShooterMotor.setDirection(DcMotor.Direction.FORWARD);
        baconAscendingMotor.setDirection(DcMotor.Direction.FORWARD);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // TODO: pidfOrig is an unused variable. Do we still need it?
        PIDFCoefficients pidfOrig = baconShooterMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);

        // Change coefficients using methods included with DcMotorEx class.
        PIDFCoefficients pidfNew = new PIDFCoefficients(NEW_P, NEW_I, NEW_D, NEW_F);
        baconShooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);
        double baconShooterMotorP = NEW_P;

        // Re-read coefficients and verify change.
        PIDFCoefficients pidfModified = baconShooterMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        double baconTargetVelocity = targetPollenVelocity;
        double baconShooterMotorVelocityChange = 0;

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double max;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral =  gamepad1.left_stick_x;
            double yaw     =  gamepad1.right_stick_x;


            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to  save the power levell for telemetry.
            double frontLeftPower  = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower   = axial - lateral + yaw;
            double backRightPower  = axial + lateral - yaw;

            // Normalize the values so no wheel power exceeds 100%
            // This ensures that the robot maintains the desired motion.
            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower  /= max;
                frontRightPower /= max;
                backLeftPower   /= max;
                backRightPower  /= max;
            }
            //this is a buttun to make it precise
            boolean baconPrecisionMode= gamepad1.left_bumper;
            if (baconPrecisionMode == true){
                frontLeftPower  /= 2;
                frontRightPower /= 2;
                backLeftPower   /= 2;
                backRightPower  /= 2;
                // Hello Friendly code reader welcome to bacon Precision mode. its a checkpoint in your code reading. it is cool and prericise.
            }
            // This is test code:
            //
            // Uncomment the following code to test your motor directions.
            // Each button should make the corresponding motor run FORWARD.
            //   1) First get all the motors to take to correct positions on the robot
            //      by adjusting your Robot Configuration if necessary.
            //   2) Then make sure they run in the correct direction by modifying the
            //      the setDirection() calls above.
            // Once the correct motors move in the correct direction re-comment this code.

            /*
            frontLeftPower  = gamepad1.x ? 1.0 : 0.0;  // X gamepad
            backLeftPower   = gamepad1.a ? 1.0 : 0.0;  // A gamepad
            frontRightPower = gamepad1.y ? 1.0 : 0.0;  // Y gamepad
            backRightPower  = gamepad1.b ? 1.0 : 0.0;  // B gamepad
            */

            // Send calculated power to wheels
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            //new section bacon_intake
            //raad state of bacon_lb
            boolean baconIntakeInput = gamepad2.right_bumper;
            float baconIntakeReverseInput = gamepad2.right_trigger;
            double baconIntakeMotorPower = 0;
            // If pressed, then track the power of BaconLB (1 or 0)
            if (baconIntakeInput == true) {
                baconIntakeMotorPower = 1;
            } else if (baconIntakeReverseInput > 0.5) {
                baconIntakeMotorPower= -1;
            } else {
                baconIntakeMotorPower = 0;
            }
            //Send to BaconInputMotor
            baconIntakeMotor.setPower(baconIntakeMotorPower);

            boolean baconShooterInput = gamepad2.left_bumper;
            float baconShooterTriggerInput = gamepad2.left_trigger;
            boolean baconShooterIncrease = gamepad2.dpad_up;
            boolean baconShooterDecrease = gamepad2.dpad_down;

            // this is where we check for change with up dpad or down dpad
            if (baconShooterIncrease == true && baconShooterMotorVelocityChange < 1000) {
                baconShooterMotorVelocityChange += 0.0001;
            } else if (baconShooterDecrease == true && baconShooterMotorVelocityChange > -1000) {
                baconShooterMotorVelocityChange -= 0.0001;
            }

            // If trigger pressed, shoot with nectar power level
            // Otherwise default to shoot with pollen power level
            if (baconShooterTriggerInput > 0.2) {
                baconTargetVelocity = targetNectarVelocity + baconShooterMotorVelocityChange;
            } else {
                baconTargetVelocity = targetPollenVelocity + baconShooterMotorVelocityChange;
            }

            // Adjust proportional
            if (gamepad2.dpadLeftWasPressed()) {
                pidfNew.p += 0.01;
            } else if (gamepad2.dpadRightWasPressed()) {
                pidfNew.p -= 0.01;
            }

            // Send to BaconInputMotor
            // TODO: This was a bug.  Still setting power instead of velocity in RPM mode.
            // baconShooterMotor.setPower(baconTargetVelocity);
            baconShooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);
            baconShooterMotor.setVelocity(baconTargetVelocity);

            // send power to bacon conveyors

            double baconAscendingPower = 0;
            double baconSliderPower = 0;
            double baconSpatulaPower = 0;
            //If pressed, then set the power of BaconConvyers (1 or 0)
            if (gamepad2.y == true) {
                baconAscendingPower = 1;
                baconSliderPower = 1;
                baconSpatulaPower = 1;
            } else if (gamepad2.a == true) {
                baconAscendingPower = -1;
                baconSliderPower = -1;
                baconSpatulaPower = -1;
            } else {
                baconAscendingPower = 0;
                baconSliderPower = 0;
                baconSpatulaPower = 0;
            }

            // Comment out old spatula by position code
            /*
            double baconSpatulaPosition = 0;
            //Send to BaconConvayers
            if(gamepad2.x == true){
                baconSpatulaPosition=0.5;
            } else{
                baconSpatulaPosition=0;
            }
            */

            baconSpatulaServo.setPower(baconSpatulaPower);
            baconSliderServo.setPower(baconSliderPower);
            baconAscendingMotor.setPower(baconAscendingPower);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.addData("Precision mode exists! ", "%s" , baconPrecisionMode ? "true" : "false" );
            telemetry.addData("Intake ballintakething", "%4.2f" , baconIntakeMotorPower );
            // telemetry.addData("Ascender power", "%4.2f" , baconAscendingPower );
            // telemetry.addData("Slider power", "%4.2f" , baconSliderPower);
            telemetry.addData("Ascender / Slider / Spatula Power", "%4.2f / %4.2f / %4.2f" ,
                    baconAscendingPower, baconSliderPower, baconSliderPower);
            // telemetry.addData("Shooter power", "%4.2f" , baconTargetVelocity );

            pidfModified = baconShooterMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
            telemetry.addData("P,I,D,F (modified)", "%.04f, %.04f, %.04f, %.04f",
                    pidfModified.p, pidfModified.i, pidfModified.d, pidfModified.f);
            // telemetry.addData("Spatula position", "%4.2f" , baconSpatulaPosition);
            // telemetry.addData("Shooter power adjustment", "%4.2f" , 0 );
            telemetry.addData("Shooter targetVelocity","%.01f",baconTargetVelocity);
            telemetry.addData("Shooter currentVelocity","%.01f",baconShooterMotor.getVelocity());
            telemetry.update();

        }
    }}
