package assignments.A2_2024205.simulation;

import assignments.A2_2024205.Fleetmanager.Car;
import assignments.A2_2024205.Fleetmanager.Truck;
import assignments.A2_2024205.Fleetmanager.Bus;
import assignments.A2_2024205.Fleetmanager.Vehicle;
import assignments.A2_2024205.Interfaces.FuelConsumable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulatorFrame extends JFrame {

    // --- MODERN DARK PALETTE ---
    private final Color BG_COLOR = new Color(30, 30, 30);
    private final Color PANEL_COLOR = new Color(45, 45, 45);
    private final Color BORDER_COLOR = new Color(70, 70, 70);

    // Text Colors
    private final Color TEXT_PRIMARY = new Color(238, 238, 238);

    // Action Colors
    private final Color PROGRESS_BAR_COLOR = new Color(0, 191, 165); // Teal/Cyan
    private final Color BTN_PRIMARY = new Color(64, 196, 255);       // Light Blue
    private final Color BTN_SUCCESS = new Color(102, 187, 106);      // Soft Green
    private final Color BTN_DANGER = new Color(239, 83, 80);         // Soft Red
    private final Color BTN_WARNING = new Color(255, 179, 0);        // Amber
    private final Color BUTTON_TEXT = new Color(30, 30, 30);         // Dark text on bright buttons

    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private Highway highway;
    private List<Thread> vehicleThreads;

    // List to track active tasks for Global Pause
    private List<VehicleTask> activeTasks;

    private List<Vehicle> fleet;
    private Map<Vehicle, Double> vehicleEfficiencyMap;
    private Map<Vehicle, Integer> vehicleTargetMap;

    // Control Flags
    private volatile boolean isResetting = false;
    private boolean isGlobalPaused = false;

    private JCheckBox syncCheckBox;
    private JButton startButton, resetButton, addVehicleButton, globalPauseButton;
    private JLabel totalCountLabel;
    private JPanel vehiclesPanel;
    private Timer guiUpdateTimer;

    public SimulatorFrame() {
        highway = new Highway();
        vehicleThreads = new ArrayList<>();
        activeTasks = new ArrayList<>();
        fleet = new ArrayList<>();
        vehicleEfficiencyMap = new HashMap<>();
        vehicleTargetMap = new HashMap<>();

        initDefaultFleet();

        setTitle("Fleet Highway Simulator (Assignment 3)");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);

        setLayout(new BorderLayout(15, 15));

        // --- 1. Top Control Panel ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        controlPanel.setBackground(PANEL_COLOR);
        controlPanel.setBorder(new LineBorder(BORDER_COLOR, 1));

        syncCheckBox = new JCheckBox("Enable Safe Mode (Sync)");
        syncCheckBox.setFont(MAIN_FONT);
        syncCheckBox.setBackground(PANEL_COLOR);
        syncCheckBox.setForeground(TEXT_PRIMARY);
        syncCheckBox.setFocusable(false);

        startButton = createStyledButton("Start Simulation", BTN_PRIMARY);
        globalPauseButton = createStyledButton("Pause All", BTN_WARNING);
        globalPauseButton.setEnabled(false);

        resetButton = createStyledButton("Reset", new Color(158, 158, 158));
        addVehicleButton = createStyledButton("+ Add Vehicle", BTN_SUCCESS);

        controlPanel.add(syncCheckBox);
        controlPanel.add(startButton);
        controlPanel.add(globalPauseButton);
        controlPanel.add(resetButton);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(addVehicleButton);

        add(controlPanel, BorderLayout.NORTH);

        // --- 2. Center Panel ---
        vehiclesPanel = new JPanel();
        vehiclesPanel.setLayout(new BoxLayout(vehiclesPanel, BoxLayout.Y_AXIS));
        vehiclesPanel.setBackground(BG_COLOR);
        vehiclesPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(vehiclesPanel);
        scrollPane.setBorder(null); // No border around the pane itself
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(BG_COLOR);

        // --- APPLY MODERN SCROLLBAR UI ---
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        // ---------------------------------

        add(scrollPane, BorderLayout.CENTER);

        // --- 3. Bottom Stats Panel ---
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        statsPanel.setBackground(PANEL_COLOR);
        statsPanel.setBorder(new LineBorder(BORDER_COLOR, 1));

        totalCountLabel = new JLabel("Total Highway Usage: 0");
        totalCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalCountLabel.setForeground(BTN_PRIMARY);
        statsPanel.add(totalCountLabel);

        add(statsPanel, BorderLayout.SOUTH);

        // --- Listeners ---
        startButton.addActionListener(e -> startSimulation());
        resetButton.addActionListener(e -> resetSimulation());
        addVehicleButton.addActionListener(e -> showAddVehicleDialog());
        globalPauseButton.addActionListener(e -> toggleGlobalPause());

        guiUpdateTimer = new Timer(50, e -> {
            totalCountLabel.setText("Total Highway Usage: " + highway.getVehicleCount());
        });

        refreshVehiclePanelPreview();
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(BUTTON_TEXT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(bg.darker(), 1),
                new EmptyBorder(8, 15, 8, 15)
        ));
        return btn;
    }

    private void initDefaultFleet() {
        Vehicle c1 = new Car("C1", "Fast Car", 200, 0, 4, 5);
        ((Car)c1).setFuelLevel(40);
        fleet.add(c1);
        vehicleEfficiencyMap.put(c1, 12.0);
        vehicleTargetMap.put(c1, 1000);

        Vehicle t1 = new Truck("T1", "Big Truck", 100, 0, 6);
        ((Truck)t1).setFuelLevel(80);
        fleet.add(t1);
        vehicleEfficiencyMap.put(t1, 6.0);
        vehicleTargetMap.put(t1, 2000);

        Vehicle b1 = new Bus("B1", "City Bus", 120, 0, 6, 40);
        ((Bus)b1).setFuelLevel(100);
        fleet.add(b1);
        vehicleEfficiencyMap.put(b1, 5.0);
        vehicleTargetMap.put(b1, 500);
    }

    private void startSimulation() {
        if (fleet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cannot simulate: Fleet is empty.", "Simulation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        isResetting = false;
        isGlobalPaused = false;
        globalPauseButton.setText("Pause All");

        startButton.setEnabled(false);
        resetButton.setEnabled(true);
        addVehicleButton.setEnabled(false);
        globalPauseButton.setEnabled(true);
        syncCheckBox.setEnabled(false);

        boolean isSyncEnabled = syncCheckBox.isSelected();
        highway.setSynchronization(isSyncEnabled);
        highway.reset();

        vehiclesPanel.removeAll();
        vehiclesPanel.revalidate();
        vehiclesPanel.repaint();

        vehicleThreads.clear();
        activeTasks.clear();

        for (Vehicle v : fleet) {
            createVehicleThread(v);
        }

        for (Thread t : vehicleThreads) {
            t.start();
        }

        guiUpdateTimer.start();

        List<Thread> runningThreads = new ArrayList<>(vehicleThreads);

        new Thread(() -> {
            for (Thread t : runningThreads) {
                try { t.join(); } catch (InterruptedException e) { e.printStackTrace(); }
            }

            // --- COMPLETION HANDLER ---
            if (!isResetting) {
                SwingUtilities.invokeLater(() -> {
                    guiUpdateTimer.stop();
                    totalCountLabel.setText("Total Highway Usage: " + highway.getVehicleCount());

                    // 1. Show the result
                    JOptionPane.showMessageDialog(this, "Simulation Complete!\nFinal Count: " + highway.getVehicleCount());

                    // 2. AUTOMATICALLY RESET FOR THE USER
                    resetSimulation();
                });
            }
        }).start();
    }

    private void toggleGlobalPause() {
        isGlobalPaused = !isGlobalPaused;
        globalPauseButton.setText(isGlobalPaused ? "Resume All" : "Pause All");
        for (VehicleTask task : activeTasks) {
            task.setPaused(isGlobalPaused);
        }
    }

    private void resetSimulation() {
        isResetting = true;
        if (guiUpdateTimer != null) guiUpdateTimer.stop();

        for (Thread t : vehicleThreads) {
            if (t.isAlive()) t.interrupt();
        }
        vehicleThreads.clear();
        activeTasks.clear();

        highway.reset();
        totalCountLabel.setText("Total Highway Usage: " + 0);

        for (Vehicle v : fleet) {
            v.setCurrentMileage(0);
            if (v instanceof FuelConsumable) {
                ((FuelConsumable) v).setFuelLevel(50.0);
            }
        }

        refreshVehiclePanelPreview();

        startButton.setEnabled(true);
        addVehicleButton.setEnabled(true);
        globalPauseButton.setEnabled(false);
        syncCheckBox.setEnabled(true);
    }

    private void createVehicleThread(Vehicle v) {
        JPanel rowPanel = new JPanel(new BorderLayout(15, 0));
        rowPanel.setBackground(PANEL_COLOR);
        rowPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 5, 5, 5),
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(12, 12, 12, 12)
                )
        ));
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        double eff = vehicleEfficiencyMap.getOrDefault(v, 10.0);
        int targetDist = vehicleTargetMap.getOrDefault(v, 1000);

        String icon = "🚗";
        if (v instanceof Truck) icon = "🚚";
        if (v instanceof Bus) icon = "🚌";

        JLabel vehicleLabel = new JLabel(String.format("<html><font size='5'>%s</font> <b style='color:#ffffff'>%s</b></html>",
                icon, v.getId()));
        vehicleLabel.setPreferredSize(new Dimension(350, 30));
        vehicleLabel.setFont(MAIN_FONT);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("0% (0/" + targetDist + " km)");
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progressBar.setForeground(PROGRESS_BAR_COLOR);
        progressBar.setBackground(new Color(60, 60, 60));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(300, 25));

        progressBar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            @Override protected Color getSelectionBackground() { return Color.BLACK; }
            @Override protected Color getSelectionForeground() { return Color.WHITE; }
        });

        VehicleTask task = new VehicleTask(v, highway, targetDist, vehicleLabel, eff, progressBar);
        activeTasks.add(task);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(PANEL_COLOR);

        JButton pauseButton = new JButton("Pause");
        pauseButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pauseButton.setFocusable(false);
        pauseButton.setBackground(new Color(80, 80, 80));
        pauseButton.setForeground(TEXT_PRIMARY);
        pauseButton.addActionListener(e -> {
            boolean currentState = task.isPaused();
            task.setPaused(!currentState);
            pauseButton.setText(currentState ? "Pause" : "Resume");
            pauseButton.setBackground(currentState ? new Color(80, 80, 80) : new Color(60, 100, 60));
        });

        JButton refuelButton = new JButton("Refuel");
        refuelButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        refuelButton.setBackground(new Color(100, 60, 60));
        refuelButton.setForeground(TEXT_PRIMARY);
        refuelButton.setFocusable(false);
        refuelButton.addActionListener(e -> task.triggerRefuel());

        JButton infoButton = new JButton("Info");
        infoButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        infoButton.setBackground(new Color(60, 80, 100));
        infoButton.setForeground(TEXT_PRIMARY);
        infoButton.setFocusable(false);
        infoButton.addActionListener(e -> showInfoDialog(task, eff, targetDist));

        JPanel centerContent = new JPanel(new BorderLayout(10, 0));
        centerContent.setBackground(PANEL_COLOR);
        centerContent.add(vehicleLabel, BorderLayout.WEST);
        centerContent.add(progressBar, BorderLayout.CENTER);

        btnPanel.add(pauseButton);
        btnPanel.add(refuelButton);
        btnPanel.add(infoButton);

        rowPanel.add(centerContent, BorderLayout.CENTER);
        rowPanel.add(btnPanel, BorderLayout.EAST);

        vehiclesPanel.add(rowPanel);
        vehiclesPanel.add(Box.createVerticalStrut(8));
        vehiclesPanel.revalidate();

        Thread t = new Thread(task);
        vehicleThreads.add(t);
    }

    private void showInfoDialog(VehicleTask task, double eff, int dist) {
        JDialog dialog = new JDialog(this, "Vehicle Dashboard", true);
        dialog.setUndecorated(false);

        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(PANEL_COLOR);
        contentPanel.setBorder(new LineBorder(BORDER_COLOR, 1));

        String message = "<html><body style='width: 300px; font-family: Segoe UI; font-size: 13px; color: #EEEEEE;'>" +
                "<h2 style='color: #40C4FF; margin-top: 5px;'>" + task.getVehicle().getId() + " Details</h2>" +
                "<table width='100%' cellpadding='4'>" +
                "<tr><td style='color:#AAAAAA'>Model:</td><td style='color:white'><b>" + task.getVehicle().getModel() + "</b></td></tr>" +
                "<tr><td style='color:#AAAAAA'>Type:</td><td style='color:white'>" + task.getVehicle().getClass().getSimpleName() + "</td></tr>" +
                "<tr><td style='color:#AAAAAA'>Efficiency:</td><td style='color:white'>" + eff + " km/L</td></tr>" +
                "<tr><td style='color:#AAAAAA'>Target:</td><td style='color:white'>" + dist + " km</td></tr>" +
                "</table>" +
                "<div style='margin-top: 15px; background-color: #383838; padding: 10px; border-radius: 6px;'>" +
                "<p style='margin:0'><b>Live Status:</b></p>" +
                "<p style='margin-top:5px'>📍 Mileage: <span style='color:#81C784'>" + String.format("%.1f", task.getCurrentMileage()) + " km</span></p>" +
                "<p style='margin:0'>⛽ Fuel: <span style='color:#FFB74D'>" + String.format("%.1f", task.getCurrentFuelRemaining()) + " L</span></p>" +
                "</div></body></html>";

        JLabel infoLabel = new JLabel(message);
        infoLabel.setBorder(new EmptyBorder(15, 20, 5, 20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(PANEL_COLOR);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JButton okButton = createStyledButton("OK", BTN_PRIMARY);
        okButton.setPreferredSize(new Dimension(100, 35));
        okButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);

        contentPanel.add(infoLabel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void refreshVehiclePanelPreview() {
        vehiclesPanel.removeAll();
        for (Vehicle v : fleet) {
            JPanel row = new JPanel(new BorderLayout(15, 0));
            row.setBackground(PANEL_COLOR);
            row.setBorder(new LineBorder(BORDER_COLOR, 1));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

            double eff = vehicleEfficiencyMap.getOrDefault(v, 0.0);
            int dist = vehicleTargetMap.getOrDefault(v, 0);

            String icon = "🚗";
            if (v instanceof Truck) icon = "🚚";
            if (v instanceof Bus) icon = "🚌";

            JLabel infoLabel = new JLabel(String.format("<html><font size='5'>%s</font> <b style='color:#ffffff; font-size:14px'>%s</b> - <span style='color:#aaaaaa'>%s</span></html>",
                    icon, v.getId(), v.getModel()));
            infoLabel.setFont(MAIN_FONT);
            infoLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

            JLabel statsLabel = new JLabel(String.format("<html><span style='color:#80CBC4'>Target: %d km</span> | <span style='color:#90CAF9'>Eff: %.1f</span></html>", dist, eff));
            statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            JPanel centerText = new JPanel(new GridLayout(1, 2));
            centerText.setBackground(PANEL_COLOR);
            centerText.add(infoLabel);
            centerText.add(statsLabel);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setBackground(PANEL_COLOR);

            JButton editButton = new JButton("Edit / Remove");
            editButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            editButton.setBackground(new Color(60, 60, 60));
            editButton.setForeground(TEXT_PRIMARY);
            editButton.setFocusable(false);
            editButton.addActionListener(e -> showEditVehicleDialog(v));

            btnPanel.add(editButton);
            row.add(centerText, BorderLayout.CENTER);
            row.add(btnPanel, BorderLayout.EAST);

            vehiclesPanel.add(row);
            vehiclesPanel.add(Box.createVerticalStrut(5));
        }
        vehiclesPanel.revalidate();
        vehiclesPanel.repaint();
    }

    private void setupDialogColors(JDialog dialog) {
        dialog.getContentPane().setBackground(PANEL_COLOR);
    }

    private void showEditVehicleDialog(Vehicle v) {
        JDialog dialog = new JDialog(this, "Edit Vehicle: " + v.getId(), true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        setupDialogColors(dialog);

        double currentFuel = (v instanceof FuelConsumable) ? ((FuelConsumable)v).getFuelLevel() : 0;
        double currentEff = vehicleEfficiencyMap.getOrDefault(v, 10.0);
        int currentDist = vehicleTargetMap.getOrDefault(v, 1000);

        JTextField idField = new JTextField(v.getId(), 15); idField.setEditable(false);
        JTextField modelField = new JTextField(v.getModel(), 15);
        JTextField efficiencyField = new JTextField(String.valueOf(currentEff), 15);
        JTextField fuelField = new JTextField(String.valueOf(currentFuel), 15);
        JTextField distanceField = new JTextField(String.valueOf(currentDist), 15);

        styleTextField(efficiencyField); styleTextField(fuelField); styleTextField(distanceField);
        styleTextField(idField); styleTextField(modelField);

        addFormField(dialog, "ID:", idField, 0);
        addFormField(dialog, "Model:", modelField, 1);
        addFormField(dialog, "Efficiency (km/L):", efficiencyField, 2);
        addFormField(dialog, "Fuel Level (L):", fuelField, 3);
        addFormField(dialog, "Run Distance (km):", distanceField, 4);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(PANEL_COLOR);

        JButton saveBtn = createStyledButton("Save Changes", BTN_PRIMARY);
        saveBtn.addActionListener(ev -> {
            try {
                if (modelField.getText().trim().isEmpty() || efficiencyField.getText().trim().isEmpty() ||
                        fuelField.getText().trim().isEmpty() || distanceField.getText().trim().isEmpty()) {
                    throw new Exception("All fields are required");
                }
                v.setModel(modelField.getText());

                double newEff = Double.parseDouble(efficiencyField.getText());
                double newFuel = Double.parseDouble(fuelField.getText());
                int newDist = Integer.parseInt(distanceField.getText());

                if (newEff <= 0 || newDist <= 0) throw new Exception("Positive values required");
                if (newFuel < 0) throw new Exception("Fuel cannot be negative");

                if (v instanceof FuelConsumable) ((FuelConsumable)v).setFuelLevel(newFuel);

                vehicleEfficiencyMap.put(v, newEff);
                vehicleTargetMap.put(v, newDist);

                refreshVehiclePanelPreview();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid Input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton removeBtn = createStyledButton("Remove", BTN_DANGER);
        removeBtn.addActionListener(ev -> {
            int confirm = JOptionPane.showConfirmDialog(dialog, "Remove " + v.getId() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                fleet.remove(v);
                vehicleEfficiencyMap.remove(v);
                vehicleTargetMap.remove(v);
                refreshVehiclePanelPreview();
                dialog.dispose();
            }
        });

        buttonPanel.add(saveBtn);
        buttonPanel.add(removeBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(15, 0, 0, 0);
        dialog.add(buttonPanel, gbc);
        dialog.setVisible(true);
    }

    private void showAddVehicleDialog() {
        JDialog dialog = new JDialog(this, "Add New Vehicle", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(this);
        setupDialogColors(dialog);

        JTextField idField = new JTextField(15);
        JTextField modelField = new JTextField(15);
        String[] types = {"Car", "Truck", "Bus"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setBackground(new Color(60,60,60));
        typeBox.setForeground(TEXT_PRIMARY);

        JTextField efficiencyField = new JTextField("10.0", 15);
        JTextField fuelField = new JTextField("50.0", 15);
        JTextField distanceField = new JTextField("1000", 15);

        styleTextField(efficiencyField); styleTextField(fuelField); styleTextField(distanceField);
        styleTextField(idField); styleTextField(modelField);

        addFormField(dialog, "Type:", typeBox, 0);
        addFormField(dialog, "Unique ID:", idField, 1);
        addFormField(dialog, "Model:", modelField, 2);
        addFormField(dialog, "Efficiency (km/L):", efficiencyField, 3);
        addFormField(dialog, "Fuel Level (L):", fuelField, 4);
        addFormField(dialog, "Run Distance (km):", distanceField, 5);

        JButton saveBtn = createStyledButton("Add Vehicle", BTN_SUCCESS);
        saveBtn.addActionListener(ev -> {
            try {
                if (idField.getText().trim().isEmpty() || modelField.getText().trim().isEmpty() ||
                        efficiencyField.getText().trim().isEmpty() || fuelField.getText().trim().isEmpty() ||
                        distanceField.getText().trim().isEmpty()) {
                    throw new Exception("All fields are required.");
                }

                String id = idField.getText().trim();
                String model = modelField.getText().trim();
                double efficiency = Double.parseDouble(efficiencyField.getText());
                double fuel = Double.parseDouble(fuelField.getText());
                int targetDistance = Integer.parseInt(distanceField.getText());
                String type = (String) typeBox.getSelectedItem();

                if (efficiency <= 0 || targetDistance <= 0) throw new Exception("Positive values required");
                if (fuel < 0) throw new Exception("Fuel cannot be negative");

                for (Vehicle existing : fleet) {
                    if (existing.getId().equalsIgnoreCase(id)) throw new Exception("ID '" + id + "' already exists.");
                }

                Vehicle v;
                if ("Car".equals(type)) { v = new Car(id, model, 180, 0, 4, 5); ((Car)v).setFuelLevel(fuel); }
                else if ("Truck".equals(type)) { v = new Truck(id, model, 140, 0, 6); ((Truck)v).setFuelLevel(fuel); }
                else { v = new Bus(id, model, 120, 0, 6, 40); ((Bus)v).setFuelLevel(fuel); }

                fleet.add(v);
                vehicleEfficiencyMap.put(v, efficiency);
                vehicleTargetMap.put(v, targetDistance);

                refreshVehiclePanelPreview();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Vehicle Added Successfully!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid Input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(15, 0, 0, 0);
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }

    private void styleTextField(JTextField tf) {
        tf.setHorizontalAlignment(JTextField.RIGHT);
        tf.setFont(MAIN_FONT);
        tf.setBackground(new Color(60, 60, 60));
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
    }

    private void addFormField(JDialog dialog, String labelText, JComponent field, int yPos) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridx = 0; gbc.gridy = yPos;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(MAIN_FONT);
        lbl.setForeground(TEXT_PRIMARY);
        dialog.add(lbl, gbc);

        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 1;
        dialog.add(field, gbc);
    }

    // --- CUSTOM SCROLLBAR UI CLASS ---
    private class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(80, 80, 80); // Dark grey thumb
            this.trackColor = BG_COLOR; // Transparent/Background track
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            // Draw rounded rectangle for the thumb
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Paint track matching background (effectively invisible)
            g.setColor(trackColor);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new SimulatorFrame().setVisible(true);
        });
    }
}