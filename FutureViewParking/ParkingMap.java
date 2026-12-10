import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class ParkingMap {
    private Map<String, String> parkingSpots;

    public ParkingMap() {
        parkingSpots = new HashMap<>();
        // Initialize parking spots
        parkingSpots.put("A1-1", "available-Deluxe");
        parkingSpots.put("A1-2", "available-Deluxe");
        parkingSpots.put("A1-3", "available-Deluxe");
        parkingSpots.put("A1-4", "available-Deluxe");
        parkingSpots.put("A1-5", "available-Deluxe");
        parkingSpots.put("A2-1", "available-Essential");
        parkingSpots.put("A2-2", "available-Essential");
        parkingSpots.put("A2-3", "available-Essential");
        parkingSpots.put("A2-4", "available-Essential");
        parkingSpots.put("A2-5", "available-Essential");
        parkingSpots.put("A2-6", "available-Essential");
    }

    public JPanel createInteractiveMap(User user, int durationHours, String carBrand, String carPlate) {
        JPanel mapPanel = new JPanel();
        mapPanel.setLayout(new BoxLayout(mapPanel, BoxLayout.Y_AXIS));
        mapPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        // Title with car info
        JLabel titleLabel = new JLabel(
            "<html><div style='text-align:center;'>" +
            "<h2>Parking Map</h2>" +
            "<p>" + carBrand + " (" + carPlate + ") - " + durationHours + " hours</p>"
        );
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mapPanel.add(titleLabel);
        mapPanel.add(Box.createRigidArea(new Dimension(0, 15)));
    
        // Parking rows
        JPanel a1Panel = createRowPanel("A1", new String[]{"A1-1", "A1-2", "A1-3", "A1-4", "Gate", "A1-5"}, user, durationHours, carBrand, carPlate);
        mapPanel.add(a1Panel);
        mapPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JPanel a2Panel = createRowPanel("A2", new String[]{"A2-1", "A2-2", "A2-3", "A2-4", "A2-5", "A2-6"}, user, durationHours, carBrand, carPlate);
        mapPanel.add(a2Panel);
        mapPanel.add(Box.createRigidArea(new Dimension(0, 20)));
    
        // Legend
        mapPanel.add(createLegendPanel());
        
        return mapPanel;
    }
    
    private JPanel createRowPanel(String rowName, String[] spots, User user, int durationHours, String carBrand, String carPlate) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JLabel rowLabel = new JLabel(rowName + ":");
        rowLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rowPanel.add(rowLabel);
        
        for (String spot : spots) {
            if (spot.equals("Gate")) {
                JLabel gateLabel = new JLabel("Gate");
                gateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                rowPanel.add(gateLabel);
            } else {
                JButton spotButton = createSpotButton(spot, user, durationHours, carBrand, carPlate);
                rowPanel.add(spotButton);
            }
        }
        
        return rowPanel;
    }
    
    private JButton createSpotButton(String spot, User user, int durationHours, String carBrand, String carPlate) {
        String status = parkingSpots.getOrDefault(spot, "invalid");
        JButton button = new JButton(spot);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(60, 30));
        button.setFocusPainted(false);
        
        // Set button color based on availability
        if (status.contains("available")) {
            button.setBackground(status.contains("Deluxe") ? new Color(173, 216, 230) : new Color(144, 238, 144));
            button.setEnabled(isSpotAvailable(spot, user.getUserType()));
        } else {
            button.setBackground(status.contains("Deluxe") ? new Color(221, 160, 221) : new Color(255, 182, 193));
            button.setEnabled(false);
        }
        
button.addActionListener(e -> {
    try {
        Reservation reservation = new Reservation(user, spot, durationHours, carBrand, carPlate);
        user.addReservation(reservation);
        parkingSpots.put(spot, "reserved-" + user.getUserType());
        
        button.setBackground(status.contains("Deluxe") ? new Color(221, 160, 221) : new Color(255, 182, 193));
        button.setEnabled(false);
        
        Window parent = SwingUtilities.getWindowAncestor(button);
        if (parent != null) {
            parent.dispose();
        }
        
        showSuccessMessage(String.format(
            "<html><div style='font-family:Segoe UI;'>" +
            "<h3>Booking Confirmed</h3>" +
            "<p>Spot: <b>%s</b></p>" +
            "<p>Car: <b>%s (%s)</b></p>" +
            "<p>Duration: <b>%d hours</b></p>" +
            "<p>Cost: <b>%.2f THB</b></p>" +
            "<p>New Balance: <b>%.2f THB</b></p>",
            spot, carBrand, carPlate, durationHours, 
            reservation.getCost(), user.getBalance()
        ));
    } catch (IllegalStateException ex) {
        showErrorMessage(ex.getMessage());
    }
});
        
        return button;
    }

private int getReservationDuration() {
    while (true) {
        String input = JOptionPane.showInputDialog(null, 
            "Enter reservation duration in hours (minimum 1 hour):",
            "Reservation Duration",
            JOptionPane.QUESTION_MESSAGE);
        
        if (input == null) return 0; // ถ้าผู้ใช้กด Cancel
        
        try {
            int hours = Integer.parseInt(input);
            if (hours >= 1) {
                return hours;
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Duration must be at least 1 hour",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, 
                "Please enter a valid number",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE);
        }
    }
}
    private JPanel createLegendPanel() {
        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(new GridLayout(0, 1, 5, 5));
        legendPanel.setBorder(BorderFactory.createTitledBorder("Legend"));
        
        legendPanel.add(createLegendItem("Available (Deluxe)", new Color(173, 216, 230)));
        legendPanel.add(createLegendItem("Reserved (Deluxe)", new Color(221, 160, 221)));
        legendPanel.add(createLegendItem("Available (Essential)", new Color(144, 238, 144)));
        legendPanel.add(createLegendItem("Reserved (Essential)", new Color(255, 182, 193)));
        
        return legendPanel;
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel itemPanel = new JPanel();
        itemPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        JLabel colorLabel = new JLabel("   ");
        colorLabel.setOpaque(true);
        colorLabel.setBackground(color);
        colorLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        itemPanel.add(colorLabel);
        itemPanel.add(textLabel);
        
        return itemPanel;
    }

    // Keep all existing methods (isSpotAvailable, bookSpot, etc.)
    public boolean isSpotAvailable(String spot, String userType) {
        String status = parkingSpots.getOrDefault(spot, null);
        if (status != null) {
            if (userType.equals("Deluxe")) {
                return status.equals("available-Deluxe") || status.equals("available-Essential");
            } else if (userType.equals("Essential")) {
                return status.equals("available-Essential");
            }
        }
        return false;
    }

    public boolean bookSpot(String spot, String userType) {
        if (parkingSpots.containsKey(spot)) {
            if (userType.equals("Deluxe")) {
                if (parkingSpots.get(spot).equals("available-Deluxe")) {
                    parkingSpots.put(spot, "reserved-Deluxe");
                    return true;
                } else if (parkingSpots.get(spot).equals("available-Essential")) {
                    parkingSpots.put(spot, "reserved-Essential");
                    return true;
                }
            } else if (userType.equals("Essential")) {
                if (parkingSpots.get(spot).equals("available-Essential")) {
                    parkingSpots.put(spot, "reserved-Essential");
                    return true;
                }
            }
        }
        return false;
    }

public void releaseSpot(String spot) {
    if (parkingSpots.containsKey(spot)) {
        String status = parkingSpots.get(spot);
        if (status.startsWith("reserved-")) {
            String userType = status.substring("reserved-".length());
            parkingSpots.put(spot, "available-" + userType);
            System.out.println("Spot " + spot + " has been released and is now available for " + userType + " users");
        }
    }
}
    private static void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(
            null, 
            "<html><div style='font-family:Segoe UI;'>" + message + "</div></html>", 
            "Success", 
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private static void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
            null, 
            "<html><div style='font-family:Segoe UI;'>" + message + "</div></html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE
        );
    }
}