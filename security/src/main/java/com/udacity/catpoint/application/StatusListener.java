package com.udacity.catpoint.application;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;

/**
 * Identifies a component that should be notified whenever the system status changes.
 * This is the corrected interface that allows listening to both alarm and arming status.
 */
public interface StatusListener {
    /**
     * Called when the AlarmStatus (NO_ALARM, PENDING, ALARM) changes.
     * @param status the new AlarmStatus
     */
    void notify(AlarmStatus status);

    /**
     * Called when the ArmingStatus (DISARMED, ARMED_HOME, ARMED_AWAY) changes.
     * @param status the new ArmingStatus
     */
    void notify(ArmingStatus status);
}