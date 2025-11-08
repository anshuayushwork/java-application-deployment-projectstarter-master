package com.udacity.catpoint.data;

import com.udacity.catpoint.application.StatusListener;
import java.util.Set;

/**
 * Interface showing the methods our security repository will implement.
 * This is the FINAL correct version.
 */
public interface SecurityRepository {
    // Sensor methods
    void addSensor(Sensor sensor);
    void removeSensor(Sensor sensor);
    void updateSensor(Sensor sensor);
    Set<Sensor> getSensors();

    // Alarm methods
    void setAlarmStatus(AlarmStatus alarmStatus);
    AlarmStatus getAlarmStatus();

    // Arming methods
    void setArmingStatus(ArmingStatus armingStatus);
    ArmingStatus getArmingStatus();

    // Listener methods
    void addStatusListener(StatusListener l);
    void removeStatusListener(StatusListener l);
}