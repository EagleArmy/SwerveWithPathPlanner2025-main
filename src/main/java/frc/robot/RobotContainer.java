// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.SignalLogger;
import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.commands.FollowPathCommand;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine.Direction;

import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.CommandSwerveDrivetrain;
import frc.robot.subsystems.ElevatorSubsystem;
import frc.robot.subsystems.HopperSubsystem;
import frc.robot.subsystems.IntakeSubsystem;
import frc.robot.subsystems.TestingMotorSystem;
import frc.robot.subsystems.ShooterSubsystem;


public class RobotContainer {
    private double MaxSpeed = TunerConstants.kSpeedAt12Volts.in(MetersPerSecond); // kSpeedAt12Volts desired top speed
    private double MaxAngularRate = RotationsPerSecond.of(0.75).in(RadiansPerSecond); // 3/4 of a rotation per second max angular velocity

    /* Setting up bindings for necessary control of the swerve drive platform */
    private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
            .withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
    private final SwerveRequest.SwerveDriveBrake brake = new SwerveRequest.SwerveDriveBrake();
    private final SwerveRequest.PointWheelsAt point = new SwerveRequest.PointWheelsAt();
    private final SwerveRequest.RobotCentric forwardStraight = new SwerveRequest.RobotCentric()
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage);

    private final SwerveRequest.FieldCentric slowdrive = new SwerveRequest.FieldCentric();

    private final Telemetry logger = new Telemetry(MaxSpeed);

    //subsystems

    private final CommandXboxController joystick = new CommandXboxController(0);

    public final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();
    private final TestingMotorSystem m_testing = new TestingMotorSystem();
    private final ElevatorSubsystem m_ElevatorSubsystem = new ElevatorSubsystem();
    public final ShooterSubsystem m_ShooterSubsystem = new ShooterSubsystem();
    public final IntakeSubsystem m_IntakeSubsystem = new IntakeSubsystem();
    public final HopperSubsystem m_HopperSubsystem = new HopperSubsystem();



    /* Path follower */
    private final SendableChooser<Command> autoChooser;

    public RobotContainer() {
        SignalLogger.start();
        SignalLogger.setPath("/home/lvuser/logs");
        autoChooser = AutoBuilder.buildAutoChooser("Tests");
        SmartDashboard.putData("Auto Mode", autoChooser);

        configureBindings();

        // Warmup PathPlanner to avoid Java pauses
        FollowPathCommand.warmupCommand().schedule();
    }

    private void configureBindings() {
        // Note that X is defined as forward according to WPILib convention,
        // and Y is defined as to the left according to WPILib convention.
        drivetrain.setDefaultCommand(
            // Drivetrain will execute this command periodically
            //normal speed
            drivetrain.applyRequest(() ->
                drive.withVelocityX(joystick.getLeftY() * MaxSpeed) // Drive forward with negative Y (forward)
                    .withVelocityY(joystick.getLeftX() * MaxSpeed) // Drive left with negative X (left)
                    .withRotationalRate(-joystick.getRightX() * MaxAngularRate) // Drive counterclockwise with negative X (left)
            )
        );
        // Slower Drive
        joystick.rightTrigger().whileTrue( drivetrain.applyRequest(() ->
        slowdrive.withVelocityX((joystick.getLeftY() * MaxSpeed)/10) // Drive forward with negative Y (forward)
            .withVelocityY((joystick.getLeftX() * MaxSpeed)/10) // Drive left with negative X (left)
            .withRotationalRate(-(joystick.getRightX() * MaxSpeed)/10) // Drive counterclockwise with negative X (left)
        ));
        // Realign Forward
        joystick.leftBumper().onTrue(drivetrain.runOnce(() -> drivetrain.seedFieldCentric()));

        // Idle while the robot is disabled. This ensures the configured
        // neutral mode is applied to the drive motors while disabled.
        final var idle = new SwerveRequest.Idle();
        RobotModeTriggers.disabled().whileTrue(
            drivetrain.applyRequest(() -> idle).ignoringDisable(true)
        );

        //joystick.a().whileTrue(drivetrain.applyRequest(() -> brake));
       // joystick.b().whileTrue(drivetrain.applyRequest(() ->
          //  point.withModuleDirection(new Rotation2d(-joystick.getLeftY(), -joystick.getLeftX()))
       // ));

        //GO STRAIGHT FORWARD AND STRAIGHT BACKWARDS!!!!!!!
        // joystick.pov(0).whileTrue(drivetrain.applyRequest(() ->
        //     forwardStraight.withVelocityX(0.5).withVelocityY(0))
        // );
        // joystick.pov(180).whileTrue(drivetrain.applyRequest(() ->
        //     forwardStraight.withVelocityX(-0.5).withVelocityY(0))
        // );

        // Run SysId routines when holding back/start and X/Y.
        // Note that each routine should be run exactly once in a single log.
        joystick.back().and(joystick.y()).whileTrue(drivetrain.sysIdDynamic(Direction.kForward));
        joystick.back().and(joystick.x()).whileTrue(drivetrain.sysIdDynamic(Direction.kReverse));
        joystick.start().and(joystick.y()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kForward));
        joystick.start().and(joystick.x()).whileTrue(drivetrain.sysIdQuasistatic(Direction.kReverse));


        //testing the motor speeds for shooter
        // joystick.x().whileTrue(new InstantCommand( () -> m_ShooterSubsystem.start())); 
        // joystick.b().whileTrue(new InstantCommand( () -> m_ShooterSubsystem.stop()));
        // joystick.y().onTrue(new InstantCommand( () -> m_ShooterSubsystem.increasetestingspeed()));
        // joystick.a().onTrue(new InstantCommand( () -> m_ShooterSubsystem.decreasetestingspeed()));
        // joystick.rightBumper().onTrue(new InstantCommand( () -> m_ShooterSubsystem.reverse()));

        //testing the motor speeds for testing
        // joystick.x().whileTrue(new InstantCommand( () -> m_testing.start())); 
        // joystick.b().whileTrue(new InstantCommand( () -> m_testing.stop()));
        // joystick.y().onTrue(new InstantCommand( () -> m_testing.increasetestingspeed()));
        // joystick.a().onTrue(new InstantCommand( () -> m_testing.decreasetestingspeed()));
        // joystick.rightBumper().onTrue(new InstantCommand( () -> m_testing.reverse()));

        //motor speed for intake
        // joystick.x().whileTrue(new InstantCommand( () -> m_IntakeSubsystem.start())); 
        // joystick.b().whileTrue(new InstantCommand( () -> m_IntakeSubsystem.stop()));
        // joystick.y().onTrue(new InstantCommand( () -> m_IntakeSubsystem.increaseintakespeed()));
        // joystick.a().onTrue(new InstantCommand( () -> m_IntakeSubsystem.decreaseintakespeed()));
        // joystick.rightBumper().onTrue(new InstantCommand( () -> m_IntakeSubsystem.reverse()));

        //hopper???
        // joystick.pov(270).onTrue(new InstantCommand(() -> m_HopperSubsystem.start()));
        // joystick.pov(90).onTrue(new InstantCommand(() -> m_HopperSubsystem.stop()));

        //turning on signal logger
        // joystick.leftTrigger().onTrue(Commands.runOnce(SignalLogger::start));
        //joystick.rightTrigger().onTrue(Commands.runOnce(SignalLogger::stop));

        //testing elevator 
        joystick.x().onTrue(new InstantCommand(() -> m_ElevatorSubsystem.moveUp()));
        joystick.y().onTrue(new InstantCommand(() -> m_ElevatorSubsystem.moveDown()));
        joystick.a().onTrue(new InstantCommand(() -> m_ElevatorSubsystem.manualstop()));

        // reset the field-centric heading on left bumper press
        joystick.leftBumper().onTrue(drivetrain.runOnce(() -> drivetrain.seedFieldCentric()));

        drivetrain.registerTelemetry(logger::telemeterize);
    }

    public Command getAutonomousCommand() {
        /* Run the path selected from the auto chooser */
        return autoChooser.getSelected();
    }
}
