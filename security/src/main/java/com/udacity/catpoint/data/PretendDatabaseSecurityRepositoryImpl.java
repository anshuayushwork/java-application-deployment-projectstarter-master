package com.udacity.catpoint.data;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.udacity.catpoint.application.StatusListener;

import java.io.FileWriter; // Import for writer
import java.io.IOException; // Import for exception
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Persists and retrieves security data from a pretend external database.
 * This is the FINAL correct version.
 */
public class PretendDatabaseSecurityRepositoryImpl implements SecurityRepository {

    private final Set<Sensor> sensors = new HashSet<>();
    private final Set<StatusListener> statusListeners = new HashSet<>();
    private final Gson gson = new Gson();

    private ArmingStatus armingStatus = ArmingStatus.DISARMED;
    private AlarmStatus alarmStatus = AlarmStatus.NO_ALARM;

    // A file to store sensor data
    private final String JSON_STORE = "sensors.json";

    public PretendDatabaseSecurityRepositoryImpl() {
        //load sensors from "database"
        // This is the FIX for the High Priority SpotBugs bug
        try (Reader reader = Files.newBufferedReader(Paths.get(JSON_STORE))) {
            // convert JSON array to list of sensors
            List<Sensor> sensorList = gson.fromJson(reader, new TypeToken<List<Sensor>>() {}.getType());
            if (sensorList != null) {
                sensors.addAll(sensorList);
            }
        } catch (Exception ex) {
            // if file doesn't exist, just continue with empty set
            if (ex instanceof java.nio.file.NoSuchFileException) {
                System.out.println("sensors.json not found, starting with no sensors.");
            } else {
                ex.printStackTrace();
            }
        }
    }

    private void writeSensors(Set<Sensor> sensors) {
        // This is the FIX for the High Priority SpotBugs bug
        try (FileWriter writer = new FileWriter(JSON_STORE)) {
            gson.toJson(sensors, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addSensor(Sensor sensor) {
        sensors.add(sensor);
        writeSensors(sensors);
    }

    @Override
    public void removeSensor(Sensor sensor) {
        sensors.remove(sensor);
        writeSensors(sensors);
    }

    @Override
    public void updateSensor(Sensor sensor) {
        sensors.removeIf(s -> s.getName().equals(sensor.getName()));
        sensors.add(sensor);
        writeSensors(sensors);
    }

    @Override
    public void setAlarmStatus(AlarmStatus alarmStatus) {
        this.alarmStatus = alarmStatus;
        // Notify listeners of the alarm status change
        statusListeners.forEach(sl -> sl.notify(alarmStatus));
    }

    @Override
    public void setArmingStatus(ArmingStatus armingStatus) {
        this.armingStatus = armingStatus;
        // Notify listeners of the arming status change
        statusListeners.forEach(sl -> sl.notify(armingStatus));
    }

    @Override
    public Set<Sensor> getSensors() {
        return new HashSet<>(sensors);
    }

    @Override
    public AlarmStatus getAlarmStatus() {
        return alarmStatus;
    }

    @Override
    public ArmingStatus getArmingStatus() {
        return armingStatus;
    }

    @Override
    public void addStatusListener(StatusListener l) {
        statusListeners.add(l);
    }

    @Override
    public void removeStatusListener(StatusListener l) {
        statusListeners.remove(l);
    }
}