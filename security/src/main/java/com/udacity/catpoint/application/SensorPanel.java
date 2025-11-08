package com.udacity.catpoint.application;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;
import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.util.HashSet;
import java.util.Set; // Added missing import

/**
 * Panel that allows users to add sensors to their system. Sensors may be
 * manually set to "active" and "inactive" to test the system.
 *
 * This is the FINAL correct version.
 */
public class SensorPanel extends JPanel implements StatusListener {

    private SecurityService securityService;

    private JLabel panelLabel = new JLabel("Sensor Management");
    private JLabel newSensorName = new JLabel("Name:");
    // *** THIS IS THE FIX for the typo ***
    private JLabel newSensorType = new JLabel("Sensor Type:");
    private JTextField newSensorNameField = new JTextField();
    private JComboBox<SensorType> newSensorTypeDropdown = new JComboBox<>(SensorType.values());
    private JButton addNewSensorButton = new JButton("Add New Sensor");

    private JPanel sensorListPanel;
    private JPanel newSensorPanel;

    public SensorPanel(SecurityService securityService) {
        super();
        setLayout(new MigLayout());
        this.securityService = securityService;

        // Register this panel as a listener for status changes
        securityService.addStatusListener(this);

        panelLabel.setFont(StyleService.HEADING_FONT);
        addNewSensorButton.addActionListener(e ->
                addSensor(new Sensor(newSensorNameField.getText(),
                        SensorType.valueOf(newSensorTypeDropdown.getSelectedItem().toString()))));

        newSensorPanel = buildAddSensorPanel();
        sensorListPanel = new JPanel();
        sensorListPanel.setLayout(new MigLayout());

        // Call updateSensorList *after* all components are initialized
        updateSensorList(sensorListPanel);

        add(panelLabel, "wrap");
        add(newSensorPanel, "span");
        add(sensorListPanel, "span");
    }

    /**
     * Builds the panel with the form for adding a new sensor
     */
    private JPanel buildAddSensorPanel() {
        JPanel p = new JPanel();
        p.setLayout(new MigLayout());
        p.add(newSensorName);
        p.add(newSensorNameField, "width 50:100:200");
        p.add(newSensorType);
        p.add(newSensorTypeDropdown, "wrap");
        p.add(addNewSensorButton, "span 3");
        return p;
    }

    /**
     * Requests the current list of sensors and updates the provided panel to display them. Sensors
     * will display in the order that they are created.
     * @param p The Panel to populate with the current list of sensors
     */
    private void updateSensorList(JPanel p) {
        p.removeAll();
        // We now fetch the *current* state of sensors from the service
        // Use a defensive copy to prevent concurrency issues
        Set<Sensor> sensors = new HashSet<>(securityService.getSensors());
        sensors.stream().sorted().forEach(s -> {
            JLabel sensorLabel = new JLabel(String.format("%s(%s): %s", s.getName(), s.getSensorType().toString(),(s.getActive() ? "Active" : "Inactive")));
            JButton sensorToggleButton = new JButton((s.getActive() ? "Deactivate" : "Activate"));
            JButton sensorRemoveButton = new JButton("Remove Sensor");

            sensorToggleButton.addActionListener(e -> setSensorActivity(s, !s.getActive()) );
            sensorRemoveButton.addActionListener(e -> removeSensor(s));

            //hard code some sizes, tsk tDsk
            p.add(sensorLabel, "width 300:300:300");
            p.add(sensorToggleButton, "width 100:100:100");
            p.add(sensorRemoveButton, "wrap");
        });

        // *** THIS IS THE FIX for the NullPointerException ***
        // We revalidate and repaint the panel *p* itself, not its parent.
        p.revalidate();
        p.repaint();
    }

    /**
     * Asks the securityService to change a sensor activation status and then rebuilds the current sensor list
     * @param sensor The sensor to update
     * @param isActive The sensor's activation status
     */
    private void setSensorActivity(Sensor sensor, Boolean isActive) {
        securityService.changeSensorActivationStatus(sensor, isActive);
        // The panel will be updated by the notify() method,
        // but calling it here makes the change instantaneous.
        // updateSensorList(sensorListPanel); // This is redundant now
    }

    /**
     * Adds a sensor to the securityService and then rebuilds the sensor list
     * @param sensor The sensor to add
     */
    private void addSensor(Sensor sensor) {
        if(securityService.getSensors().size() < 4) {
            // FIX: Call the correct method signature
            securityService.addSensor(sensor);
            updateSensorList(sensorListPanel);
        } else {
            JOptionPane.showMessageDialog(null, "To add more than 4 sensors, please subscribe to our Premium Membership!");
        }
    }

    /**
     * Remove a sensor from the securityService and then rebuild the sensor list
     * @param sensor The sensor to remove
     */
    private void removeSensor(Sensor sensor) {
        // FIX: Call the correct method signature
        securityService.removeSensor(sensor);
        updateSensorList(sensorListPanel);
    }

    //
    // --- NEW METHODS REQUIRED BY STATUSLISTENER ---
    //

    /**
     * This method is called by the SecurityService when the ALARM state changes.
     * We update our sensor list in case the service changed sensor states.
     */
    @Override
    public void notify(AlarmStatus status) {
        updateSensorList(sensorListPanel);
    }

    /**
     * This method is called by the SecurityService when the ARMING state changes.
     * This is the core fix: when the system is armed, this method is called,
     * and it refreshes the sensor list, showing them as inactive.
     */
    @Override
    public void notify(ArmingStatus status) {
        updateSensorList(sensorListPanel);
    }
}