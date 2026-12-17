package org.example.devicesimulator;

import org.example.devicesimulator.dto.DeviceNameDTO;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class DeviceSimulatorApp {

    private final JSpinner interval = new JSpinner(
            new SpinnerNumberModel(600, 1, 86_400, 1)
    );
    private final JTextField demoDate = new JTextField(
            LocalDate.now(DeviceSimulator.CONSUMPTION_ZONE).minusDays(1).toString(), 10
    );
    private final JButton startButton = new JButton("Start live");
    private final JButton stopButton = new JButton("Stop");
    private final JButton generateButton = new JButton("Generate demo day");
    private final JTextArea log = new JTextArea(12, 60);

    private final DefaultListModel<DeviceNameDTO> deviceModel = new DefaultListModel<>();
    private final JList<DeviceNameDTO> deviceList = new JList<>(deviceModel);
    private final JButton refreshButton = new JButton("Refresh devices");

    private Thread publisher;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DeviceSimulatorApp().show());
    }

    private void refreshDevices() {
        refreshButton.setEnabled(false);
        updateStartButton();

        new SwingWorker<List<DeviceNameDTO>, Void>() {
            @Override
            protected List<DeviceNameDTO> doInBackground() throws Exception {
                return DeviceSimulator.listDevices();
            }

            @Override
            protected void done() {
                try {
                    List<DeviceNameDTO> devices = get();
                    deviceModel.clear();
                    devices.forEach(deviceModel::addElement);
                    appendLog("Loaded %d monitored device(s).".formatted(devices.size()));
                } catch (Exception exception) {
                    Throwable cause = exception.getCause();
                    appendLog("Could not load devices: "
                            + (cause == null ? exception.getMessage() : cause.getMessage()));
                } finally {
                    refreshButton.setEnabled(true);
                    updateStartButton();
                }
            }
        }.execute();
    }

    private void updateStartButton() {
        boolean canStart = publisher == null
                && refreshButton.isEnabled()
                && !deviceList.isSelectionEmpty();
        startButton.setEnabled(canStart);
        generateButton.setEnabled(canStart);
    }

    private void show() {
        var form = new JPanel(new GridLayout(0, 2, 8, 8));
        deviceList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        deviceList.setVisibleRowCount(5);
        updateStartButton();

        refreshButton.addActionListener(event -> refreshDevices());
        deviceList.addListSelectionListener(event -> updateStartButton());
        form.add(new JLabel("Publish interval (seconds)"));
        form.add(interval);
        form.add(startButton);
        form.add(stopButton);
        form.add(new JLabel("Demo date (YYYY-MM-DD)"));
        form.add(demoDate);
        form.add(generateButton);
        form.add(refreshButton);

        log.setEditable(false);
        stopButton.setEnabled(false);
        startButton.addActionListener(event -> start(null));
        generateButton.addActionListener(event -> startDemoDay());
        stopButton.addActionListener(event -> stop());

        var frame = new JFrame("Device Data Simulator");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                stop();
            }
        });
        frame.add(form, BorderLayout.NORTH);
        frame.add(new JScrollPane(deviceList), BorderLayout.CENTER);
        frame.add(new JScrollPane(log), BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        refreshDevices();
    }

    private void startDemoDay() {
        try {
            start(LocalDate.parse(demoDate.getText().trim()));
        } catch (DateTimeParseException exception) {
            appendLog("Enter the demo date as YYYY-MM-DD.");
        }
    }

    private void start(LocalDate historyDate) {
        String ids = deviceList.getSelectedValuesList().stream()
                .map(DeviceNameDTO::deviceId)
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        if (ids.isEmpty()) {
            appendLog("Select at least one device.");
            return;
        }

        int seconds = (Integer) interval.getValue();
        stopButton.setEnabled(true);

        publisher = new Thread(() -> {
            try {
                if (historyDate == null) {
                    DeviceSimulator.run(ids, seconds, this::appendLog);
                } else {
                    DeviceSimulator.generateDay(ids, historyDate, this::appendLog);
                }
            } catch (InterruptedException exception) {
                appendLog("Simulator stopped.");
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                appendLog("Simulator error: " + exception.getMessage());
            } finally {
                SwingUtilities.invokeLater(() -> {
                    publisher = null;
                    updateStartButton();
                    stopButton.setEnabled(false);
                });
            }
        }, "device-simulator-publisher");

        updateStartButton();
        publisher.start();
    }

    private void stop() {
        if (publisher != null) {
            stopButton.setEnabled(false);
            publisher.interrupt();
        }
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            log.append(message + System.lineSeparator());
            log.setCaretPosition(log.getDocument().getLength());
        });
    }
}
