package src.gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import src.exceptions.*;
import src.fleet.FleetManager;
import src.interfaces.*;
import src.vehicles.*;
import src.simulation.HighwayCounter;

public class FleetSimulatorGUI extends JFrame {
	private FleetManager fleetManager;
	private JTextArea statusArea;
	private JLabel highwayLabel, raceConditionLabel;
	private JButton startButton, pauseButton, resumeButton, stopButton;
	private JButton addVehicleButton, removeVehicleButton, refuelVehicleButton;
	private JToggleButton toggle;
	private Timer updateTimer;

	public FleetSimulatorGUI() {
		fleetManager = new FleetManager();
		initializeGUI();
		setupDemoVehicles();
	}

	private void initializeGUI() {
		setTitle("Fleet Simulator");
		JPanel content = new JPanel(new BorderLayout(11, 11));
		content.setBorder(BorderFactory.createEmptyBorder(11, 11, 11, 11));
		setContentPane(content);
		content.add(createControlPanel(), BorderLayout.NORTH);
		content.add(createStatusPanel(), BorderLayout.CENTER);
		content.add(createManagementPanel(), BorderLayout.SOUTH);
		setupTimer();
		pack();
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
	}

	private JPanel createControlPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panel.setBorder(BorderFactory.createTitledBorder("Controls"));

		startButton = new JButton("Start");
		pauseButton = new JButton("Pause");
		resumeButton = new JButton("Resume");
		stopButton = new JButton("Stop");
		toggle = new JToggleButton("Synchronization: ON", true);

		startButton.addActionListener(e -> startSimulation());
		pauseButton.addActionListener(e -> pauseSimulation());
		resumeButton.addActionListener(e -> resumeSimulation());
		stopButton.addActionListener(e -> stopSimulation());
		toggle.addActionListener(e -> toggleSynchronization());

		panel.add(startButton);
		panel.add(pauseButton);
		panel.add(resumeButton);
		panel.add(stopButton);
		panel.add(toggle);

		return panel;
	}

	private JPanel createStatusPanel() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createTitledBorder("Live Status"));

		JPanel summaryPanel = new JPanel(new GridLayout(1, 2, 10, 0));
		highwayLabel = new JLabel("Highway Total: 0 km");
		highwayLabel.setFont(highwayLabel.getFont().deriveFont(Font.BOLD, 15f));

		raceConditionLabel = new JLabel("No Race Condition", SwingConstants.RIGHT);

		summaryPanel.add(highwayLabel);
		summaryPanel.add(raceConditionLabel);

		statusArea = new JTextArea(12, 60);
		statusArea.setEditable(false);
		statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		statusArea.setMargin(new Insets(7, 9, 7, 9));
		statusArea.setLineWrap(false);
		statusArea.setWrapStyleWord(false);

		panel.add(summaryPanel, BorderLayout.NORTH);
		panel.add(new JScrollPane(statusArea), BorderLayout.CENTER);

		return panel;
	}

	private JPanel createManagementPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
		panel.setBorder(BorderFactory.createTitledBorder("Fleet Management"));

		addVehicleButton = new JButton("Add Vehicle");
		refuelVehicleButton = new JButton("Refuel Vehicle");
		removeVehicleButton = new JButton("Remove Vehicle");

		addVehicleButton.addActionListener(e -> addVehicle());
		refuelVehicleButton.addActionListener(e -> refuelVehicle());
		removeVehicleButton.addActionListener(e -> removeVehicle());

		panel.add(addVehicleButton);
		panel.add(refuelVehicleButton);
		panel.add(removeVehicleButton);

		return panel;
	}

	private void setupDemoVehicles() {
		try {
			fleetManager.addVehicle(new Car("CAR001", "Toyota", 180, 0, 4));
			fleetManager.addVehicle(new Truck("TRK001", "Mahindra", 120, 0, 6));
			fleetManager.addVehicle(new Bus("BUS001", "Volvo Bus", 100, 0, 6));

			for (Vehicle v : fleetManager.getFleet()) {
				if (v instanceof FuelConsumable) {
					((FuelConsumable) v).refuel(100);
				}
			}

			updateStatus();
		} catch (Exception e) {
			statusArea.append("Error Setting up the Demo: " + e.getMessage() + "\n");
		}
	}

	private void setupTimer() {
		updateTimer = new Timer(1000, e -> updateGUI());
	}

	private void updateGUI() {
		highwayLabel.setText("Highway Total: " + HighwayCounter.getTotalDistance() + " km");
		updateStatus();

		String report = fleetManager.getRaceConditionReport();
		if (report.contains("Race Condition Detected!")) {
			raceConditionLabel.setText("Race Condition Detected!");
			raceConditionLabel.setForeground(Color.RED);
		} else {
			raceConditionLabel.setText("No Race Condition");
			raceConditionLabel.setForeground(Color.GREEN);
		}
	}

	private void updateStatus() {
		statusArea.setText("");
		List<Vehicle> vehicles = fleetManager.getFleet();
		if (vehicles.isEmpty()) {
			statusArea.append("No vehicles in the fleet.\n");
		}

		for (Vehicle v : vehicles) {
			String mode;
			if (v.isRunning()) {
				mode = v.isPaused() ? "Mode: Paused" : "Mode: Running";
			} else {
				mode = "Mode: Stopped";
			}

			String fuelInfo = "Fuel: N/A";
			if (v instanceof FuelConsumable) {
				double fuelLevel = ((FuelConsumable) v).getFuelLevel();
				if (fuelLevel <= 0.1) {
					fuelInfo = "Fuel Over";
				} else {
					fuelInfo = String.format("Fuel: %.1f L", fuelLevel);
				}
			}

			statusArea.append(String.format(
					"%-8s %-18s | Mileage: %6.0f km | %-12s | %s%n", v.getId(), v.getModel(), v.getCurrentMileage(),
					fuelInfo, mode));
		}

		statusArea.append("\n" + fleetManager.getRaceConditionReport());
		statusArea.setCaretPosition(statusArea.getDocument().getLength());
	}

	private void startSimulation() {
		fleetManager.startSimulation();
		updateTimer.start();
	}

	private void pauseSimulation() {
		for (Vehicle v : fleetManager.getFleet()) {
			v.pauseDriving();
		}
	}

	private void resumeSimulation() {
		for (Vehicle v : fleetManager.getFleet()) {
			v.resumeDriving();
		}
	}

	private void stopSimulation() {
		fleetManager.stopSimulation();
		updateTimer.stop();
		updateGUI();
	}

	private void toggleSynchronization() {
		boolean enabled = toggle.isSelected();
		fleetManager.setSynchronizationForAll(enabled);
		toggle.setText("Synchronization: " + (enabled ? "ON" : "OFF"));
		updateStatus();
		statusArea.append("\nSynchronization " + (enabled ? "ENABLED" : "DISABLED") + "\n");
		statusArea.setCaretPosition(statusArea.getDocument().getLength());
	}

	private void addVehicle() {
		VehicleFormData formData = promptVehicleData();
		if (formData == null) {
			return;
		}

		try {
			Vehicle newVehicle = buildVehicle(formData);
			fleetManager.addVehicle(newVehicle);
			if (newVehicle instanceof FuelConsumable && formData.initialFuel > 0) {
				((FuelConsumable) newVehicle).refuel(formData.initialFuel);
			}
			updateStatus();
		} catch (InvalidOperationException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Add Vehicle", JOptionPane.ERROR_MESSAGE);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, "Error adding vehicle: " + e.getMessage(), "Add Vehicle",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void refuelVehicle() {
		List<Vehicle> fuelCapable = new ArrayList<>();
		for (Vehicle vehicle : fleetManager.getFleet()) {
			if (vehicle instanceof FuelConsumable) {
				fuelCapable.add(vehicle);
			}
		}

		if (fuelCapable.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No fuel-consuming vehicles available.", "Refuel Vehicle",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		List<String> labels = new ArrayList<>();
		for (Vehicle vehicle : fuelCapable) {
			String label = vehicle.getId() + " - " + vehicle.getModel();
			labels.add(label);
		}

		JComboBox<String> vehicleCombo = new JComboBox<>(labels.toArray(new String[0]));
		JTextField amountField = new JTextField("50", 10);

		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(4, 4, 4, 4);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 0;
		gbc.gridy = 0;
		panel.add(new JLabel("Vehicle:"), gbc);
		gbc.gridx = 1;
		panel.add(vehicleCombo, gbc);
		gbc.gridx = 0;
		gbc.gridy = 1;
		panel.add(new JLabel("Fuel Amount (L):"), gbc);
		gbc.gridx = 1;
		panel.add(amountField, gbc);

		while (true) {
			int result = JOptionPane.showConfirmDialog(this, panel, "Refuel Vehicle", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (result != JOptionPane.OK_OPTION) {
				return;
			}

			String amountText = amountField.getText().trim();
			try {
				double amount = Double.parseDouble(amountText);
				if (amount <= 0) {
					throw new IllegalArgumentException("Fuel amount must be positive.");
				}
				Vehicle selectedVehicle = fuelCapable.get(vehicleCombo.getSelectedIndex());
				fleetManager.refuelVehicle(selectedVehicle.getId(), amount);
				updateStatus();
				JOptionPane.showMessageDialog(this, "Refueled " + selectedVehicle.getId() + " with " + amount + " L.",
						"Refuel Vehicle", JOptionPane.INFORMATION_MESSAGE);
				return;
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Please enter a numeric value for the fuel amount.",
						"Invalid Input", JOptionPane.ERROR_MESSAGE);
			} catch (InvalidOperationException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Refuel Vehicle", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}
	}

	private void removeVehicle() {
		if (fleetManager.getFleet().isEmpty()) {
			JOptionPane.showMessageDialog(this, "No vehicles to remove!");
			return;
		}

		String[] vehicleIds = fleetManager.getFleet().stream()
				.map(Vehicle::getId).toArray(String[]::new);

		String choice = (String) JOptionPane.showInputDialog(this,
				"Select vehicle to remove:", "Remove Vehicle",
				JOptionPane.QUESTION_MESSAGE, null, vehicleIds, vehicleIds[0]);

		if (choice != null) {
			try {
				fleetManager.removeVehicle(choice);
				updateStatus();
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this, "Error removing vehicle: " + e.getMessage());
			}
		}
	}

	private Vehicle buildVehicle(VehicleFormData data) throws Exception {
		switch (data.type) {
			case "Car":
				return new Car(data.id, data.model, data.maxSpeed, 0, data.wheels);
			case "Truck":
				return new Truck(data.id, data.model, data.maxSpeed, 0, data.wheels);
			case "Bus":
				return new Bus(data.id, data.model, data.maxSpeed, 0, data.wheels);
			default:
				throw new IllegalArgumentException("Unknown vehicle type: " + data.type);
		}
	}

	private VehicleFormData promptVehicleData() {
		String[] vehicleTypes = { "Car", "Truck", "Bus" };
		String typeValue = vehicleTypes[0];
		String idValue = "";
		String modelValue = "";
		String wheelsValue = "";
		String speedValue = formatDouble(100);
		String fuelValue = formatDouble(100);

		while (true) {
			JComboBox<String> typeCombo = new JComboBox<>(vehicleTypes);
			typeCombo.setSelectedItem(typeValue);

			JTextField idField = new JTextField(idValue, 12);
			JTextField modelField = new JTextField(modelValue, 12);
			JTextField maxSpeedField = new JTextField(speedValue, 8);
			JTextField wheelsField = new JTextField(6);
			JTextField fuelField = new JTextField(fuelValue, 8);

			typeCombo.addActionListener(event -> {
				String selected = (String) typeCombo.getSelectedItem();
				maxSpeedField.setText(formatDouble(100));
				fuelField.setText(formatDouble(100));
			});

			JPanel panel = new JPanel(new GridBagLayout());
			GridBagConstraints gbc = new GridBagConstraints();
			gbc.insets = new Insets(4, 4, 4, 4);
			gbc.fill = GridBagConstraints.HORIZONTAL;
			gbc.gridx = 0;
			gbc.gridy = 0;
			panel.add(new JLabel("Vehicle Type:"), gbc);
			gbc.gridx = 1;
			panel.add(typeCombo, gbc);

			gbc.gridx = 0;
			gbc.gridy = 1;
			panel.add(new JLabel("Vehicle ID:"), gbc);
			gbc.gridx = 1;
			panel.add(idField, gbc);

			gbc.gridx = 0;
			gbc.gridy = 2;
			panel.add(new JLabel("Model:"), gbc);
			gbc.gridx = 1;
			panel.add(modelField, gbc);

			gbc.gridx = 0;
			gbc.gridy = 3;
			panel.add(new JLabel("Max Speed (km/h):"), gbc);
			gbc.gridx = 1;
			panel.add(maxSpeedField, gbc);

			gbc.gridx = 0;
			gbc.gridy = 4;
			panel.add(new JLabel("Wheels:"), gbc);
			gbc.gridx = 1;
			panel.add(wheelsField, gbc);

			gbc.gridx = 0;
			gbc.gridy = 5;
			panel.add(new JLabel("Initial Fuel (L):"), gbc);
			gbc.gridx = 1;
			panel.add(fuelField, gbc);

			int result = JOptionPane.showConfirmDialog(this, panel, "Add Vehicle", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (result != JOptionPane.OK_OPTION) {
				return null;
			}

			typeValue = (String) typeCombo.getSelectedItem();
			idValue = idField.getText().trim();
			modelValue = modelField.getText().trim();
			speedValue = maxSpeedField.getText().trim();
			wheelsValue = wheelsField.getText().trim();
			fuelValue = fuelField.getText().trim();

			try {
				if (idValue.isEmpty() || modelValue.isEmpty()) {
					throw new IllegalArgumentException("ID and Model are required.");
				}
				double maxSpeed = Double.parseDouble(speedValue);
				int wheels = Integer.parseInt(wheelsValue);
				double initialFuel = fuelValue.isEmpty() ? 0 : Double.parseDouble(fuelValue);
				if (maxSpeed <= 0) {
					throw new IllegalArgumentException("Max speed must be positive.");
				}
				if (wheels <= 0) {
					throw new IllegalArgumentException("Number of wheels must be positive.");
				}
				if (initialFuel < 0) {
					throw new IllegalArgumentException("Initial fuel cannot be negative.");
				}
				return new VehicleFormData(typeValue, idValue, modelValue, maxSpeed, wheels, initialFuel);
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Please enter numeric values for speed, wheels, and fuel.",
						"Invalid Input", JOptionPane.ERROR_MESSAGE);
			} catch (IllegalArgumentException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private String formatDouble(double value) {
		if (value == (long) value) {
			return String.format("%d", (long) value);
		}
		return String.format("%.1f", value);
	}

	private static class VehicleFormData {
		final String type;
		final String id;
		final String model;
		final double maxSpeed;
		final int wheels;
		final double initialFuel;

		VehicleFormData(String type, String id, String model, double maxSpeed, int wheels, double initialFuel) {
			this.type = type;
			this.id = id;
			this.model = model;
			this.maxSpeed = maxSpeed;
			this.wheels = wheels;
			this.initialFuel = initialFuel;
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new FleetSimulatorGUI());
	}

	public static void launch() {
		SwingUtilities.invokeLater(() -> new FleetSimulatorGUI());
	}
}
