package frc.robot.subsystems;

import edu.wpi.first.util.sendable.SendableRegistry;

import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.units.measure.Angle;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import frc.robot.Constants.TestingConstants;
import frc.robot.Constants.ElevatorConstants;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;


public class TestingMotorSystem extends SubsystemBase {

    private final TalonFX TestingMotor = new TalonFX(TestingConstants.testMotorID);
    public double testingspeed;

    
    public TestingMotorSystem() {

    testingspeed = 0.30;
    // Let's name everything on the LiveWindow
    addChild("TestingMotor", TestingMotor);


    var testingMotorConfiguration = new TalonFXConfiguration();
    testingMotorConfiguration.MotorOutput.Inverted = InvertedValue.CounterClockwise_Positive;
    testingMotorConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    TestingMotor.getConfigurator().apply( testingMotorConfiguration );
        
    // // set slot 0 gains
    var slot0ConfigsLeft = testingMotorConfiguration.Slot0;
    slot0ConfigsLeft.kS = 0.25; // Add 0.25 V output to overcome static friction
    slot0ConfigsLeft.kV = 0.15; // A velocity target of 1 rps results in 0.12 V output
    slot0ConfigsLeft.kA = 0.01; // An acceleration of 1 rps/s requires 0.01 V output
    slot0ConfigsLeft.kP = 4.8; // A position error of 2.5 rotations results in 12 V output   //4.8 originally
    slot0ConfigsLeft.kI = 0; // no output for integrated error
    slot0ConfigsLeft.kD = 0.1; // A velocity error of 1 rps results in 0.1 V output

    // // set Motion Magic settings
    var motionMagicConfigsLeft = testingMotorConfiguration.MotionMagic;
    motionMagicConfigsLeft.MotionMagicCruiseVelocity = 20; // Target cruise velocity of 80 rps
    motionMagicConfigsLeft.MotionMagicAcceleration = 40; // Target acceleration of 160 rps/s (0.5 seconds)
    motionMagicConfigsLeft.MotionMagicJerk = 400; // Target jerk of 1600 rps/s/s (0.1 seconds)
    // 20, 40, 400
    // 8000, 16000, 160000

    // // set Motion Magic settings
    var motionMagicConfigsRight = testingMotorConfiguration.MotionMagic;
    motionMagicConfigsRight.MotionMagicCruiseVelocity = 20; // Target cruise velocity of 80 rps
    motionMagicConfigsRight.MotionMagicAcceleration = 40; // Target acceleration of 160 rps/s (0.5 seconds)
    motionMagicConfigsRight.MotionMagicJerk = 400; // Target jerk of 1600 rps/s/s (0.1 seconds)

    TestingMotor.getConfigurator().apply(testingMotorConfiguration);
   // CoralRightMotor.getConfigurator().apply(CoralRightMotorConfiguration);
    }

    public Angle getLeftEncoderPosition() {
        var rotorPosSignal = TestingMotor.getRotorPosition();
        var rotorPos = rotorPosSignal.getValue();
        return rotorPos;
      }
        public void start()
        {
            TestingMotor.set(testingspeed);
            System.out.println("Testing Speed: " + testingspeed);

        }

        public void reverse() {
          TestingMotor.set(-testingspeed);
        }

        public void stop() {
            TestingMotor.set( 0 );
           // CoralRightMotor.set( 0 );
            //extramotor.set(0);
          }
        
        public void increasetestingspeed() {
            testingspeed += 0.05;
            System.out.println("Testing Speed: " + testingspeed);
          }
          public void decreasetestingspeed() {
            testingspeed -= 0.05;
            System.out.println("Testing Speed: " + testingspeed);
        
          }
          public void log() {
            // SmartDashboard.putData("CoralMotor", CoralMotor);
            //System.out.println("Value: " + getEnterSensorRange());
          }
          
          /** Call log method every loop. */
          @Override
          public void periodic() {
            //SmartDashboard.putNumber("Extender Position", getEncoderPosition());
            log();
          }
    }
