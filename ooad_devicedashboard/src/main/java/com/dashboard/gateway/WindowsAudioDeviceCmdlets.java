package com.dashboard.gateway;

import com.dashboard.domain.AudioDevice;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeUnit;

final class WindowsAudioDeviceCmdlets {
    private static final String LIST_RECORDING_DEVICES = """
            Import-Module AudioDeviceCmdlets -ErrorAction Stop -WarningAction SilentlyContinue
            Get-AudioDevice -List |
              Where-Object { $_.Type -eq 'Recording' } |
              ForEach-Object {
                $id = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$_.ID))
                $name = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$_.Name))
                Write-Output ($id + [char]9 + $name)
              }
            """;
    private static final String GET_DEFAULT_RECORDING_DEVICE = """
            Import-Module AudioDeviceCmdlets -ErrorAction Stop -WarningAction SilentlyContinue
            $device = Get-AudioDevice -Recording -ErrorAction Stop
            $id = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$device.ID))
            $name = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$device.Name))
            Write-Output ($id + [char]9 + $name)
            """;
    private static final String SET_DEFAULT_RECORDING_DEVICE = """
            Import-Module AudioDeviceCmdlets -ErrorAction Stop -WarningAction SilentlyContinue
            Set-AudioDevice -ID $env:DEVICE_DASHBOARD_AUDIO_ID -DefaultOnly -ErrorAction Stop | Out-Null
            """;

    List<AudioDevice> listRecordingDevices() {
        List<AudioDevice> devices = new ArrayList<>();
        for (String line : run(LIST_RECORDING_DEVICES, null).lines().toList()) {
            if (line.isBlank()) {
                continue;
            }
            AudioDevice device = parseDevice(line);
            if (device != null) {
                devices.add(device);
            }
        }
        return List.copyOf(devices);
    }

    AudioDevice getDefaultRecordingDevice() {
        String output = run(GET_DEFAULT_RECORDING_DEVICE, null).strip();
        if (output.isEmpty()) {
            throw new IllegalStateException("Windows did not report a default recording device.");
        }
        AudioDevice device = parseDevice(output);
        if (device == null) {
            throw new IllegalStateException("Windows returned an invalid default recording device.");
        }
        return device;
    }

    void setDefaultRecordingDevice(AudioDevice device) {
        run(SET_DEFAULT_RECORDING_DEVICE, device.id());
    }

    private static AudioDevice parseDevice(String line) {
        String[] fields = line.split("\\t", -1);
        if (fields.length != 2) {
            throw new IllegalStateException("Windows returned an invalid recording-device entry.");
        }
        try {
            String id = new String(Base64.getDecoder().decode(fields[0]), StandardCharsets.UTF_8);
            String name = new String(Base64.getDecoder().decode(fields[1]), StandardCharsets.UTF_8);
            return new AudioDevice(id, name);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Windows returned an invalid recording-device entry.", exception);
        }
    }

    private static String run(String script, String deviceId) {
        ProcessBuilder builder = new ProcessBuilder(
                "powershell.exe", "-NoLogo", "-NoProfile", "-NonInteractive", "-Command", script)
                .redirectErrorStream(true);
        if (deviceId != null) {
            builder.environment().put("DEVICE_DASHBOARD_AUDIO_ID", deviceId);
        }

        Process process;
        try {
            process = builder.start();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not start Windows PowerShell for audio-device control.", exception);
        }

        try {
            if (!process.waitFor(15, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("Windows audio-device command timed out.");
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            if (process.exitValue() != 0) {
                throw new IllegalStateException("Windows audio-device command failed (exit code "
                        + process.exitValue() + "). If AudioDeviceCmdlets is not installed, run "
                        + "'Install-Module -Name AudioDeviceCmdlets -Scope CurrentUser'. "
                        + output);
            }
            return output;
        } catch (InterruptedException exception) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Windows audio-device command was interrupted.", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read Windows audio-device command output.", exception);
        }
    }
}
