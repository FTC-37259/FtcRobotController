package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * Created by Tom on 9/26/17.  Updated 9/24/2021 for PIDF.
 * This assumes that you are using a REV Robotics Control Hub or REV Robotics Expansion Hub
 * as your DC motor controller.  This OpMode uses the extended/enhanced
 * PIDF-related functions of the DcMotorEx class.
 */

@Autonomous(name="Concept: Change PIDF", group = "Concept")
public class ConceptChangePIDF extends LinearOpMode {

    // our DC motor
    DcMotorEx motorExShooterBacon;

    public static final double NEW_P = 1.2;
    public static final double NEW_I = 0;
    public static final double NEW_D = 0;
    public static final double NEW_F = 12;
    // These values are for illustration only; they must be set
    // and adjusted for each motor based on its planned usage.

    public void runOpMode() {
        // Get reference to DC motor.
        // Since we are using the Control Hub or Expansion Hub,
        // cast this motor to a DcMotorEx object.
        motorExShooterBacon = (DcMotorEx)hardwareMap.get(DcMotor.class, "bacon_shooter");

        // wait for start command
        waitForStart();

        // Get the PIDF coefficients for the RUN_USING_ENCODER RunMode.
        PIDFCoefficients pidfOrig = motorExShooterBacon.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);

        // Change coefficients using methods included with DcMotorEx class.
        PIDFCoefficients pidfNew = new PIDFCoefficients(NEW_P, NEW_I, NEW_D, NEW_F);
        motorExShooterBacon.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);
        double baconShooterMotorP = NEW_P;

        // Re-read coefficients and verify change.
        PIDFCoefficients pidfModified = motorExShooterBacon.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        double targetVelocity=1520;

        // display info to user
        while(opModeIsActive()) {
            boolean baconShooterIncrease = gamepad2.dpad_up;
            boolean baconShooterDecrease = gamepad2.dpad_down;


            //this is where we check for change with up dpad or down dpad
            if (baconShooterIncrease == true && baconShooterMotorP < 6) {
                baconShooterMotorP += 0.0001;
            } else if (baconShooterDecrease == true && baconShooterMotorP > 0.1) {
                baconShooterMotorP -= 0.0001;
            }

            pidfNew.p=baconShooterMotorP;
            motorExShooterBacon.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);
            pidfModified = motorExShooterBacon.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);


            if (gamepad2.yWasPressed()) {
                targetVelocity += 10;
            } else if (gamepad2.aWasPressed()) {
                targetVelocity -= 10;
            }
            motorExShooterBacon.setVelocity(targetVelocity);


            telemetry.addData("Runtime (sec)", "%.01f", getRuntime());
            telemetry.addData("P,I,D,F (orig)", "%.04f, %.04f, %.04f, %.04f",
                    pidfOrig.p, pidfOrig.i, pidfOrig.d, pidfOrig.f);
            telemetry.addData("P,I,D,F (modified)", "%.04f, %.04f, %.04f, %.04f",
                    pidfModified.p, pidfModified.i, pidfModified.d, pidfModified.f);
            telemetry.addData("targetVelocity", "%.01f",targetVelocity);
            telemetry.addData("currentVelocity", "%.01f", motorExShooterBacon.getVelocity());
            telemetry.update();
        }
    }
}
