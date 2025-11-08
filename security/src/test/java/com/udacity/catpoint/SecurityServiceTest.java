package com.udacity.catpoint;

// Import all necessary classes
import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;
import com.udacity.catpoint.data.SecurityRepository;
import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;
import com.udacity.catpoint.image.ImageService;
import com.udacity.catpoint.service.SecurityService;
// import com.udacity.catpoint.application.StatusListener;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

// Import all static methods for assertions and mockito
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

/**
 * Unit test for SecurityService.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Fixes "UnnecessaryStubbingException" errors
public class SecurityServiceTest {

    // The class we are testing
    private SecurityService securityService_anshuayush;

    // These are our "fake" (mocked) dependencies
    @Mock
    private ImageService imageService_anshuayush;

    @Mock
    private SecurityRepository securityRepository_anshuayush;

    // A helper method to create a unique sensor for tests
    private Sensor createNewSensor() {
        return new Sensor("Test Sensor", SensorType.DOOR);
    }

    // This method runs before EACH test
    @BeforeEach
    void setUp() {
        // We create a *new* SecurityService for every test,
        // injecting our "fake" (mocked) dependencies.
        securityService_anshuayush = new SecurityService(securityRepository_anshuayush, imageService_anshuayush);
    }

    //
    // --- TEST CASES ---
    //

    /**
     * Requirement 1: If alarm is armed and a sensor becomes activated,
     * put the system into pending alarm status.
     */
    @Test
    void armedAlarm_sensorActivated_setAlarmStatusPending() {
        // ARRANGE
        when(securityRepository_anshuayush.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        // This line fixes the NullPointerException by mocking the *read* call
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        Sensor testSensor = createNewSensor();

        // ACT
        securityService_anshuayush.changeSensorActivationStatus(testSensor, true);

        // ASSERT
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.PENDING);
    }

    /**
     * Requirement 2: If alarm is armed and a sensor becomes activated
     * and the system is already pending alarm, set off the alarm.
     */
    @Test
    void armedAlarm_sensorActivated_whenPending_setAlarmStatusAlarm() {
        // ARRANGE
        when(securityRepository_anshuayush.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(AlarmStatus.PENDING);
        Sensor testSensor = createNewSensor();

        // ACT
        securityService_anshuayush.changeSensorActivationStatus(testSensor, true);

        // ASSERT
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.ALARM);
    }

    /**
     * Requirement 3: If pending alarm and all sensors are inactive,
     * return to no alarm state.
     */
    @Test
    void alarmPending_lastSensorDeactivated_setsStatusNoAlarm() {
        // ARRANGE
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(AlarmStatus.PENDING);
        Sensor lastActiveSensor = createNewSensor();
        lastActiveSensor.setActive(true); // This sensor was the last active one

        // When the service checks, it finds no *other* active sensors
        when(securityRepository_anshuayush.getSensors()).thenReturn(Set.of(lastActiveSensor));

        // ACT
        // We now deactivate the last active sensor
        securityService_anshuayush.changeSensorActivationStatus(lastActiveSensor, false);

        // ASSERT
        // The system should return to NO_ALARM
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.NO_ALARM);
    }


    /**
     * Requirement 4: If alarm is active, change in sensor state
     * should not affect the alarm state. (Tests both activation and deactivation)
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void alarmActive_sensorChangesState_noChangeToAlarm(boolean sensorState) {
        // ARRANGE
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        Sensor kitchenSensor = createNewSensor();

        // ACT
        securityService_anshuayush.changeSensorActivationStatus(kitchenSensor, sensorState);

        // ASSERT
        // Verify that the alarm status was *never* changed
        verify(securityRepository_anshuayush, never()).setAlarmStatus(any(AlarmStatus.class));
    }


    /**
     * Requirement 5: If a sensor is activated while already active
     * and the system is in pending state, change it to alarm state.
     */
    @Test
    void alarmPending_activeSensorReactivated_setsStatusAlarm() {
        // ARRANGE
        when(securityRepository_anshuayush.getArmingStatus()).thenReturn(ArmingStatus.ARMED_AWAY); // Arming status doesn't matter, just needs to be armed
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(AlarmStatus.PENDING);
        Sensor motionSensor = createNewSensor();
        motionSensor.setActive(true); // Sensor is already active

        // ACT
        // We activate the *same sensor again*
        securityService_anshuayush.changeSensorActivationStatus(motionSensor, true);

        // ASSERT
        // The system should go to ALARM
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.ALARM);
    }

    /**
     * Requirement 6: If a sensor is deactivated while already inactive,
     * make no changes to the alarm state. (Tests all alarm states)
     */
    @ParameterizedTest
    @EnumSource(AlarmStatus.class)
    void inactiveSensorDeactivated_noChangeToAlarm(AlarmStatus currentStatus) {
        // ARRANGE
        when(securityRepository_anshuayush.getAlarmStatus()).thenReturn(currentStatus);
        Sensor windowSensor = createNewSensor();
        windowSensor.setActive(false); // Sensor is already inactive

        // ACT
        securityService_anshuayush.changeSensorActivationStatus(windowSensor, false);

        // ASSERT
        verify(securityRepository_anshuayush, never()).setAlarmStatus(any(AlarmStatus.class));
    }

    /**
     * Requirement 7: If the camera image contains a cat while
     * the system is armed-home, put the system into alarm status.
     */
    @Test
    void catDetected_whenArmedHome_setsStatusAlarm() {
        // ARRANGE
        // Mock the camera feed to return true for a cat
        when(imageService_anshuayush.imageContainsCat(any(BufferedImage.class), anyFloat())).thenReturn(true);
        // Set the arming status to ARMED_HOME
        when(securityRepository_anshuayush.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);

        // ACT
        // Process a new image
        securityService_anshuayush.processImage(mock(BufferedImage.class));

        // ASSERT
        // Verify the alarm was set
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.ALARM);
    }

    /**
     * Requirement 8 (Part 1): If the camera image does not contain a cat,
     * change the status to no alarm as long as the sensors are not active.
     */
    @Test
    void noCatDetected_allSensorsInactive_setsStatusNoAlarm() {
        // ARRANGE
        // Mock the camera feed to return false (no cat)
        when(imageService_anshuayush.imageContainsCat(any(BufferedImage.class), anyFloat())).thenReturn(false);
        // Mock the repository to return an empty set of sensors (all inactive)
        when(securityRepository_anshuayush.getSensors()).thenReturn(new HashSet<>());

        // ACT
        securityService_anshuayush.processImage(mock(BufferedImage.class));

        // ASSERT
        // Verify the system is set to NO_ALARM
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    /**
     * Requirement 8 (Part 2): If the camera image does not contain a cat,
     * but sensors *are* active, do NOT change the alarm status.
     */
    @Test
    void noCatDetected_sensorsActive_noChangeToAlarm() {
        // ARRANGE
        when(imageService_anshuayush.imageContainsCat(any(BufferedImage.class), anyFloat())).thenReturn(false);
        Sensor activeSensor = createNewSensor();
        activeSensor.setActive(true);
        when(securityRepository_anshuayush.getSensors()).thenReturn(Set.of(activeSensor));

        // ACT
        securityService_anshuayush.processImage(mock(BufferedImage.class));

        // ASSERT
        // Verify the alarm status was *not* changed
        verify(securityRepository_anshuayush, never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }


    /**
     * Requirement 9: If the system is disarmed,
     * set the status to no alarm.
     */
    @Test
    void systemDisarmed_setsStatusNoAlarm() {
        // ARRANGE
        // (no arrangement needed)

        // ACT
        // We call the method to disarm the system
        securityService_anshuayush.setArmingStatus(ArmingStatus.DISARMED);

        // ASSERT
        // Verify the alarm status is set to NO_ALARM
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    /**
     * Requirement 10: If the system is armed (home or away),
     * reset all sensors to inactive.
     */
    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class, names = {"ARMED_HOME", "ARMED_AWAY"})
    void systemArmed_resetsAllSensorsToInactive(ArmingStatus newArmingStatus) {
        // ARRANGE
        // Create a set of sensors that are currently active
        Set<Sensor> activeSensors = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            Sensor s = new Sensor("Sensor " + i, SensorType.WINDOW);
            s.setActive(true);
            activeSensors.add(s);
        }
        when(securityRepository_anshuayush.getSensors()).thenReturn(activeSensors);

        // ACT
        // We arm the system
        securityService_anshuayush.setArmingStatus(newArmingStatus);

        // ASSERT
        // Verify that all sensors in our set are now inactive
        activeSensors.forEach(sensor -> {
            assertFalse(sensor.getActive());
        });
    }

    /**
     * Requirement 11: If the system is armed-home while
     * the camera shows a cat, set the alarm status to alarm.
     */
    @Test
    void armingHome_catAlreadyDetected_setsStatusAlarm() {
        // ARRANGE
        // This is the fix: simulate that a cat was ALREADY detected *before* arming
        when(imageService_anshuayush.imageContainsCat(any(BufferedImage.class), anyFloat())).thenReturn(true);
        securityService_anshuayush.processImage(mock(BufferedImage.class)); // This sets the internal catDetected flag to true

        // ACT
        // Now, we arm the system to ARMED_HOME
        securityService_anshuayush.setArmingStatus(ArmingStatus.ARMED_HOME);

        // ASSERT
        // The alarm should be set immediately
        verify(securityRepository_anshuayush).setAlarmStatus(AlarmStatus.ALARM);
    }
}

