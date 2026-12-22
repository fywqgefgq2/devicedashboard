package com.dashboard.automation;

import com.dashboard.domain.LogEntry;
import com.dashboard.domain.AudioDevice;
import com.dashboard.domain.PresenceState;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.gateway.IOSGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.SettingsRepository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MicrophoneController implements IRssiListener {
    private static final Logger LOGGER = Logger.getLogger(MicrophoneController.class.getName());

    private final SettingsRepository settings;
    private final IOSGateway osGateway;
    private final LogRepository logs;
    private final AudioDevice homeMicrophone;
    private AudioDevice awayMicrophone;
    private AudioDevice lastInput;
    private boolean away;

    public MicrophoneController(SettingsRepository settings, IOSGateway osGateway, LogRepository logs) {
        this.settings = settings;
        this.osGateway = osGateway;
        this.logs = logs;
        homeMicrophone = osGateway.getDefaultMicrophone();
        awayMicrophone = settings.loadAwayMicrophone().orElse(null);
        lastInput = homeMicrophone;
    }

    public synchronized boolean handlePresence(int rssi) {
        RssiThresholds thresholds = settings.load();
        updatePresence(thresholds.compare(rssi));
        AudioDevice microphone = away && awayMicrophone != null ? awayMicrophone : homeMicrophone;
        return selectMicrophone(microphone);
    }

    public synchronized boolean setAwayMicrophone(AudioDevice microphone) {
        if (microphone == null) {
            throw new IllegalArgumentException("Away microphone is required");
        }
        if (away && !selectMicrophone(microphone)) {
            return false;
        }
        settings.saveAwayMicrophone(microphone);
        awayMicrophone = microphone;
        return true;
    }

    public synchronized AudioDevice getAwayMicrophone() {
        return awayMicrophone;
    }

    public List<AudioDevice> listAvailableMicrophones() {
        return osGateway.listMicrophones();
    }

    private boolean selectMicrophone(AudioDevice microphone) {
        if (microphone.id().equals(lastInput.id())) {
            return true;
        }
        try {
            if (!osGateway.setDefaultMicrophone(microphone)) {
                LOGGER.warning("The operating system did not accept microphone selection: " + microphone.name());
                return false;
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "Could not select microphone: " + microphone.name(), exception);
            return false;
        }
        lastInput = microphone;
        logs.save(LogEntry.create("Выбран входной микрофон: " + microphone.name() + "."));
        return true;
    }

    private void updatePresence(PresenceState presence) {
        if (presence == PresenceState.AWAY) {
            away = true;
        } else if (presence == PresenceState.PRESENT) {
            away = false;
        }
    }

    @Override
    public void onRssiUpdate(int rssi) {
        handlePresence(rssi);
    }
}
