package com.udacity.catpoint.application;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus; // Required import
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.Color; // Required import

/**
 * Displays the current status of the system. Implements the StatusListener
 * interface so that it can be notified whenever the status changes.
 */
public class DisplayPanel extends JPanel implements StatusListener {

    private JLabel currentStatusLabel;

    public DisplayPanel(SecurityService securityService) {
        super();
        setLayout(new MigLayout());

        securityService.addStatusListener(this);

        JLabel panelLabel = new JLabel("Very Secure Home Security");
        JLabel systemStatusLabel = new JLabel("System Status:");
        currentStatusLabel = new JLabel();

        panelLabel.setFont(StyleService.HEADING_FONT);

        notify(securityService.getAlarmStatus());

        add(panelLabel, "span 2, wrap");
        add(systemStatusLabel);
        add(currentStatusLabel, "wrap");
    }

    /**
     * This method is called by the SecurityService when the ALARM state changes.
     */
    @Override
    public void notify(AlarmStatus status) {
        currentStatusLabel.setText(status.getDescription());
        // FIX: Replaced buggy status.getColor() with correct logic
        if (status == AlarmStatus.ALARM) {
            currentStatusLabel.setBackground(Color.RED);
            currentStatusLabel.setOpaque(true);
        } else {
            // Revert to default background
            currentStatusLabel.setOpaque(false);
            currentStatusLabel.setBackground(this.getBackground());
        }
    }

    /**
     * This is the new method required by the StatusListener interface.
     * This panel doesn't care about ArmingStatus, so the method is empty.
     */
    @Override
    public void notify(ArmingStatus status) {
        // no behavior necessary
    }

    // The old catDetected() and sensorStatusChanged() methods are now
    // correctly removed, as they are no longer part of the interface.
}