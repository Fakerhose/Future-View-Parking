import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class ParkingApp {
    private static List<User> users = new ArrayList<>();
    private static ParkingMap parkingMap = new ParkingMap();
    private static User currentUser = null;
    private static final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private static final Color SECONDARY_COLOR = new Color(240, 240, 240);

 public static void main(String[] args) {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        
        // ตั้งค่าสีสำหรับปุ่มใน JOptionPane
        UIManager.put("OptionPane.buttonBackground", PRIMARY_COLOR); // สีพื้นหลังปุ่ม
        UIManager.put("OptionPane.buttonForeground", Color.BLACK);   // สีตัวอักษรปุ่ม (ดำ)
        UIManager.put("Button.foreground", Color.BLACK);             // สีตัวอักษรปุ่มทั่วไป
        
        // ตั้งค่าสีพื้นหลัง
        UIManager.put("OptionPane.background", SECONDARY_COLOR);
        UIManager.put("Panel.background", SECONDARY_COLOR);
        
        // ตั้งค่าสีปุ่มหลัก
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", Color.BLACK);  // ตัวอักษรปุ่มเป็นสีดำ
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
    } catch (Exception e) {
        e.printStackTrace();
    }

    showAuthMenu();
}
  public static ParkingMap getParkingMap() {
        return parkingMap;
    }
    private static void showAuthMenu() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel title = new JLabel("Parking App");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JButton registerBtn = createStyledButton("Register");
        JButton loginBtn = createStyledButton("Login");
        JButton exitBtn = createStyledButton("Exit");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 1, 10, 10));
        buttonPanel.setBackground(SECONDARY_COLOR);
        buttonPanel.add(registerBtn);
        buttonPanel.add(loginBtn);
        buttonPanel.add(exitBtn);
        
        panel.add(buttonPanel);
        
        // Create custom dialog
        JDialog dialog = new JDialog();
        dialog.setTitle("Main Menu");
        dialog.setContentPane(panel);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setModal(true);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        
        // Add action listeners
        registerBtn.addActionListener(e -> {
            closeCurrentWindow();
            registerUser();
        });
        
        loginBtn.addActionListener(e -> {
            closeCurrentWindow();
            loginUser();
        });
        
        exitBtn.addActionListener(e -> {
            closeCurrentWindow();
            int confirm = JOptionPane.showConfirmDialog(
                null, 
                "Are you sure you want to exit?", 
                "Exit", 
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            } else {
                showAuthMenu();
            }
        });
        
        dialog.setVisible(true);
    }

private static void registerUser() {
    JPanel panel = createStyledPanel();
    panel.setLayout(new GridLayout(5, 2, 10, 5)); // ลดจาก 6 แถวเหลือ 5 แถว (ลบ Type)

    JTextField usernameField = new JTextField(15);
    JPasswordField passwordField = new JPasswordField(15);
    JTextField phoneField = new JTextField(15);
    JTextField firstNameField = new JTextField(15);
    JTextField lastNameField = new JTextField(15);

    addFormField(panel, "Username:", usernameField);
    addFormField(panel, "Password:", passwordField);
    addFormField(panel, "Phone:", phoneField);
    addFormField(panel, "First Name:", firstNameField);
    addFormField(panel, "Last Name:", lastNameField);

    int result = JOptionPane.showConfirmDialog(
        null, 
        panel, 
        "Register", 
        JOptionPane.OK_CANCEL_OPTION, 
        JOptionPane.PLAIN_MESSAGE
    );
    if (result != JOptionPane.OK_OPTION) {
        closeCurrentWindow();
        return;
    }

    if (result == JOptionPane.OK_OPTION) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String phone = phoneField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String userType = "Essential"; // กำหนดให้ทุกคนเป็น Essential โดย default

        // Validation (เหมือนเดิม)
        if (username.isEmpty() || password.isEmpty() || phone.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            showErrorMessage("Please fill in all fields!");
            closeCurrentWindow();
            return;
        }

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                showErrorMessage("Username already exists!");
                closeCurrentWindow();
                return;
            }
        }
        if (!phone.matches("\\d+")) {
            showErrorMessage("Phone number must contain only numbers!");
            closeCurrentWindow();
            return;
        }

        if (password.length() < 6) {
            showErrorMessage("Password must contain at least six characters!");
            closeCurrentWindow();
            return;
        }

        // สร้าง User ใหม่ (ทุกคนเป็น Essential)
        User newUser = new User(username, password, phone, firstName, lastName, userType);
        users.add(newUser);
        currentUser = newUser;
        showSuccessMessage("Sign in Successful!");
        showMainMenu();
    }
}

    private static void loginUser() {
        JPanel panel = createStyledPanel();
    panel.setLayout(new GridLayout(2, 2, 10, 5)); // Username + Password

    JTextField usernameField = new JTextField(15);
    JPasswordField passwordField = new JPasswordField(15);

    addFormField(panel, "Username:", usernameField);
    addFormField(panel, "Password:", passwordField);

    int result = JOptionPane.showConfirmDialog(
        null, 
        panel, 
        "Login", 
        JOptionPane.OK_CANCEL_OPTION, 
        JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // ตรวจสอบข้อมูลล็อกอิน
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username) && user.getPassword().equals(password)) {
                currentUser = user;
                showSuccessMessage("Log-In Success ! Welcome, " + currentUser.getFirstName());
                showMainMenu();
                return;
            }
        }
        showErrorMessage("Username or Password incorrect!");
    }else{
        closeCurrentWindow();
        return;
    }
    
    
}
    private static void showMainMenu() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getFirstName() + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(welcomeLabel);
        
        JLabel typeLabel = new JLabel("Account Type: " + currentUser.getUserType());
        typeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(typeLabel);
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        String[] options = {
            "Book Parking Spot", 
            "View Reservation History", 
            "Top Up / Check Balance", 
            "Edit Profile", 
            "Upgrade to Deluxe", 
            "Logout"
        };
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(options.length, 1, 10, 10));
        buttonPanel.setBackground(SECONDARY_COLOR);
        
        for (String option : options) {
            JButton button = createStyledButton(option);
            buttonPanel.add(button);
            
            button.addActionListener(e -> {
                handleMainMenuOption(option);
            });
        }
        
        panel.add(buttonPanel);
        
        JDialog dialog = new JDialog();
        dialog.setTitle("Main Menu");
        dialog.setContentPane(panel);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setModal(true);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private static void handleMainMenuOption(String option) {
        closeCurrentWindow();
        
        switch (option) {
            case "Book Parking Spot":
                bookParkingSpot();
                break;
            case "View Reservation History":
                viewReservationHistory();
                break;
            case "Top Up / Check Balance":
                manageBalance();
                break;
            case "Edit Profile":
                editProfile();
                break;
            case "Upgrade to Deluxe":
                upgradeToDeluxe();
                break;
            case "Logout":
                currentUser = null;
                showSuccessMessage("Logged out successfully.");
                showAuthMenu();
                return;
        }
        
        showMainMenu();
    }

    private static void bookParkingSpot() {
    // Car information collection
    JPanel carPanel = new JPanel(new GridLayout(3, 2, 10, 5));
    JTextField carBrandField = new JTextField();
    JTextField carPlateField = new JTextField();
    JCheckBox rememberCarCheckbox = new JCheckBox("Remember this car");

    carPanel.add(new JLabel("Car Brand:"));
    carPanel.add(carBrandField);
    carPanel.add(new JLabel("Car Plate:"));
    carPanel.add(carPlateField);
    carPanel.add(new JLabel(""));
    carPanel.add(rememberCarCheckbox);

    int carResult = JOptionPane.showConfirmDialog(
        null, 
        carPanel, 
        "Enter Car Details", 
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (carResult != JOptionPane.OK_OPTION) {
        closeCurrentWindow();
        return; // User cancelled
    }

    String carBrand = carBrandField.getText().trim();
    String carPlate = carPlateField.getText().trim().toUpperCase();

    if (carBrand.isEmpty() || carPlate.isEmpty()) {
        showErrorMessage("Please fill in all car details");
        return;
    }

    // Store car info if requested
    if (rememberCarCheckbox.isSelected()) {
        currentUser.setCarBrand(carBrand);
        currentUser.setCarPlate(carPlate);
    }

    // Duration selection with pricing info
String durationMessage = "<html><div style='font-family:Segoe UI;'>" +
    "<h3>Parking Duration</h3>" +
    (currentUser.getUserType().equals("Deluxe") ? 
        "<p><b>FREE</b> for Deluxe members</p>" :
        "<p>First 2 hours: <b>FREE</b></p>" +
        "<p>Additional hours: <b>10 THB/hour</b></p>") +
    "<p>Current balance: <b>" + String.format("%.2f THB", currentUser.getBalance()) + "</b></p>" +
    "<p>Enter duration in hours (minimum 1):</p>" +
    "</div></html>";

    Integer duration = null;
    while (duration == null) {
        String input = JOptionPane.showInputDialog(
            null, 
            durationMessage, 
            "Parking Duration", 
            JOptionPane.QUESTION_MESSAGE
        );

        if (input == null) {
            return; // User cancelled
        }

        try {
            int hours = Integer.parseInt(input);
            if (hours < 1) {
                showErrorMessage("Duration must be at least 1 hour");
                continue;
            }

            // Calculate expected cost
 double expectedCost = currentUser.getUserType().equals("Deluxe") ? 
    0.0 : Math.max(0, (hours - 2)) * 10.0;
            
            // Check balance
            if (currentUser.getBalance() < expectedCost) {
                showErrorMessage(String.format(
                    "Insufficient balance! You need %.2f THB but only have %.2f THB",
                    expectedCost,
                    currentUser.getBalance()
                ));
                continue;
            }
            
            duration = hours;
        } catch (NumberFormatException e) {
            showErrorMessage("Please enter a valid number");
        }
    }
    
    // Calculate time information
    LocalDateTime startTime = LocalDateTime.now();
    LocalDateTime endTime = startTime.plusHours(duration);
    double cost = Math.max(0, (duration - 2)) * 10.0;
    
    // Show booking confirmation with time details
    int confirm = JOptionPane.showConfirmDialog(
        null,
        "<html><div style='font-family:Segoe UI; padding:10px;'>" +
        "<h3>Confirm Parking Booking</h3>" +
        "<p><b>Car:</b> " + carBrand + " (" + carPlate + ")</p>" +
        "<p><b>Start Time:</b> " + startTime.format(DateTimeFormatter.ofPattern("HH:mm")) + "</p>" +
        "<p><b>End Time:</b> " + endTime.format(DateTimeFormatter.ofPattern("HH:mm")) + "</p>" +
        "<p><b>Duration:</b> " + duration + " hours</p>" +
        "<p><b>Cost:</b> " + String.format("%.2f THB", cost) + "</p>" +
        "<p><b>Current Balance:</b> " + String.format("%.2f THB", currentUser.getBalance()) + "</p>" +
        "</div></html>",
        "Confirm Booking",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.INFORMATION_MESSAGE
    );

    if (confirm != JOptionPane.OK_OPTION) {
        return; // User cancelled
    }

    // Show parking spot selection
    JDialog bookingDialog = new JDialog();
    bookingDialog.setTitle("Select Parking Spot - " + carBrand + " (" + carPlate + ")");
    bookingDialog.setModal(true);
    
    // Create panel with time information header
    JPanel wrapperPanel = new JPanel(new BorderLayout());
    wrapperPanel.add(new JLabel(
        "<html><div style='font-family:Segoe UI; padding:10px;'>" +
        "<b>Booking Details:</b><br>" +
        "Car: " + carBrand + " (" + carPlate + ")<br>" +
        "Time: " + startTime.format(DateTimeFormatter.ofPattern("HH:mm")) + " - " + 
                  endTime.format(DateTimeFormatter.ofPattern("HH:mm")) + "<br>" +
        "Duration: " + duration + " hours | Cost: " + String.format("%.2f THB", cost) +
        "</div></html>"
    ), BorderLayout.NORTH);
    
    // Add the parking map
    wrapperPanel.add(parkingMap.createInteractiveMap(currentUser, duration, carBrand, carPlate), 
        BorderLayout.CENTER);
    
    bookingDialog.add(wrapperPanel);
    bookingDialog.pack();
    bookingDialog.setLocationRelativeTo(null);
    bookingDialog.setVisible(true);
}

    private static void viewReservationHistory() {
        
        if (currentUser.getReservationHistory().isEmpty()) {
            showErrorMessage("<html><div style='text-align:center;'>" +
                "No reservations found.<br>Please book a parking spot first.</div></html>");
            showMainMenu();
            return;
        }

    // Column names including time information
    String[] columnNames = {"Spot", "Car", "Time Range", "Duration", "Cost", "Status", "Actions"};
    
    Object[][] data = new Object[currentUser.getReservationHistory().size()][columnNames.length];

    for (int i = 0; i < currentUser.getReservationHistory().size(); i++) {
        Reservation reservation = currentUser.getReservationHistory().get(i);
        data[i][0] = reservation.getSpot();
        data[i][1] = reservation.getCarBrand() + " (" + reservation.getCarPlate() + ")";
        data[i][2] = "<html>" + reservation.getFormattedStartTime() + " -<br>" + 
                     reservation.getFormattedEndTime() + "</html>";
        data[i][3] = reservation.getDurationHours() + " hours";
        data[i][4] = String.format("%.2f THB", reservation.getCost());
        data[i][5] = "<html><b>" + reservation.getStatus() + "</b><br>" + 
                     (reservation.getStatus().equals("Active") ? 
                     "Expires: " + reservation.getFormattedEndTime() : "") + "</html>";
        data[i][6] = "Cancel";
    }

    JTable table = new JTable(data, columnNames) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 6; // Only action column is editable
        }
        
        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 6) ? JButton.class : Object.class;
        }
    };

    // Improve table appearance
    table.setRowHeight(60); // Increased for multi-line cells
    table.setShowGrid(false);
    table.setIntercellSpacing(new Dimension(0, 5));
    
    // Column sizing
    table.getColumnModel().getColumn(2).setPreferredWidth(120); // Time range
    table.getColumnModel().getColumn(5).setPreferredWidth(120); // Status
    
    // Center align all columns except Time Range
    DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(JLabel.CENTER);
    for (int i = 0; i < table.getColumnCount(); i++) {
        if (i != 2) { // Skip time range column
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // Add button renderer and editor
    table.getColumn("Actions").setCellRenderer(new ButtonRenderer());
    table.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox(), currentUser));

    // Create scroll pane with improved styling
    JScrollPane scrollPane = new JScrollPane(table) {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(900, 400);
        }
    };
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    
    // Create header with user info
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.add(new JLabel(
        "<html><div style='font-family:Segoe UI; padding:10px; text-align:center;'>" +
        "<h2>Reservation History</h2>" +
        "<p>User: " + currentUser.getUsername() + " | " + 
        "Current Balance: " + String.format("%.2f THB", currentUser.getBalance()) + "</p>" +
        "</div></html>"
    ), BorderLayout.NORTH);

    // Main panel combining components
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.add(headerPanel, BorderLayout.NORTH);
    mainPanel.add(scrollPane, BorderLayout.CENTER);
    mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Create dialog
    JDialog historyDialog = new JDialog();
    historyDialog.setTitle("Reservation History - " + currentUser.getUsername());
    historyDialog.setContentPane(mainPanel);
    historyDialog.pack();
    historyDialog.setLocationRelativeTo(null);
    historyDialog.setModal(true);
    historyDialog.setVisible(true);
    historyDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    historyDialog.addWindowListener(new WindowAdapter() {
    @Override
    public void windowClosed(WindowEvent e) {
        showMainMenu(); // กลับไปเมนูหลักเมื่อปิด
    }
});
}

        private static void manageBalance() {
            // Check if user has credit card info, if not prompt for it
            if (!currentUser.hasCompleteCreditCardInfo()) {
                JPanel cardPanel = new JPanel(new GridLayout(3, 2, 10, 5));
                JTextField cardNumberField = new JTextField();
                JTextField expiryField = new JTextField();
                JTextField ccvField = new JTextField();
        
                cardPanel.add(new JLabel("Card Number:"));
                cardPanel.add(cardNumberField);
                cardPanel.add(new JLabel("Expiry (MM/YY):"));
                cardPanel.add(expiryField);
                cardPanel.add(new JLabel("CCV:"));
                cardPanel.add(ccvField);
        
                int cardResult = JOptionPane.showConfirmDialog(
                    null, 
                    cardPanel, 
                    "Add Credit Card", 
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                );
        
                if (cardResult == JOptionPane.OK_OPTION) {
                    try {
                        // Validate and set card info
                        currentUser.setCreditCardNumber(cardNumberField.getText().trim());
                        currentUser.setCreditCardExpiry(expiryField.getText().trim());
                        currentUser.setCreditCardCcv(ccvField.getText().trim());
                        
                        // Verify all card fields were set successfully
                        if (!currentUser.hasCompleteCreditCardInfo()) {
                            showErrorMessage("Please complete all credit card fields");
                            return;
                        }
                    } catch (IllegalArgumentException e) {
                        showErrorMessage(e.getMessage());
                        return;
                    }
                } else {
                    return; // User canceled
                }
            }
        
            // Show current balance and get top-up amount
            String balanceMessage = String.format(
                "<html><div style='font-family:Segoe UI;'>" +
                "<h3>Balance Management</h3>" +
                "<p>Current balance: <b>%s</b></p>" +
                "<p>Enter top-up amount (1-10,000 THB):</p>" +
                "</div></html>",
                formatBalance(currentUser.getBalance())
            );
        
            String topUpAmountStr = null;
            boolean validInput = false;
            
            // Keep asking until valid input or cancel
            while (!validInput) {
                topUpAmountStr = JOptionPane.showInputDialog(
                    null, 
                    balanceMessage, 
                    "Top Up", 
                    JOptionPane.QUESTION_MESSAGE
                );
        
                // User pressed cancel
                if (topUpAmountStr == null) {
                    closeCurrentWindow();
                    return;
                }
        
                try {
                    double amount = Double.parseDouble(topUpAmountStr);
                    
                    if (amount <= 0) {
                        showErrorMessage("Amount must be greater than 0");
                    } else if (amount > 10000) {
                        showErrorMessage("Maximum top-up amount is 10,000 THB");
                    } else {
                        // Valid amount - perform top-up
                        currentUser.topUp(amount);
                        showSuccessMessage(String.format(
                            "Top-up successful! New balance: %s",
                            formatBalance(currentUser.getBalance())
                        ));
                        validInput = true;
                    }
                } catch (NumberFormatException e) {
                    showErrorMessage("Please enter a valid number");
                } catch (IllegalArgumentException e) {
                    showErrorMessage(e.getMessage());
                }
            }
        }
        
        // Helper method to format balance display
        private static String formatBalance(double balance) {
            return String.format("%.2f THB", balance);
        }

        private static void editProfile() {
            JPanel panel = new JPanel();
            panel.setBackground(new Color(240, 240, 240));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            panel.setLayout(new GridLayout(5, 2, 10, 5));
            
            // Current values
            String currentFirstName = currentUser.getFirstName();
            String currentLastName = currentUser.getLastName();
            String currentCardNumber = currentUser.getCreditCardNumber() != null ? currentUser.getCreditCardNumber() : "";
            String currentCardExpiry = currentUser.getCreditCardExpiry() != null ? currentUser.getCreditCardExpiry() : "MM/YY";
            String currentCardCcv = currentUser.getCreditCardCcv() != null ? currentUser.getCreditCardCcv() : "";
            
            // Create form fields
            JTextField firstNameField = new JTextField(currentFirstName, 15);
            JTextField lastNameField = new JTextField(currentLastName, 15);
            JTextField cardNumberField = new JTextField(currentCardNumber, 15);
            JTextField cardExpiryField = new JTextField(currentCardExpiry, 7);
            JTextField cardCcvField = new JTextField(currentCardCcv, 4);
            
            // Add fields to panel
            JLabel firstNameLabel = new JLabel("First Name:");
            firstNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(firstNameLabel);
            panel.add(firstNameField);
            
            JLabel lastNameLabel = new JLabel("Last Name:");
            lastNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(lastNameLabel);
            panel.add(lastNameField);
            
            JLabel cardNumberLabel = new JLabel("Card Number:");
            cardNumberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(cardNumberLabel);
            panel.add(cardNumberField);
            
            JLabel expiryLabel = new JLabel("Expiry (MM/YY):");
            expiryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(expiryLabel);
            panel.add(cardExpiryField);
            
            JLabel ccvLabel = new JLabel("CCV:");
            ccvLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(ccvLabel);
            panel.add(cardCcvField);
            
            int result = JOptionPane.showConfirmDialog(
                null, 
                panel, 
                "Edit Profile", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE
            );
            
            if (result == JOptionPane.OK_OPTION) {
                // Get values from fields
                String newFirstName = firstNameField.getText().trim();
                String newLastName = lastNameField.getText().trim();
                String newCardNumber = cardNumberField.getText().trim();
                String newCardExpiry = cardExpiryField.getText().trim();
                String newCardCcv = cardCcvField.getText().trim();
                
                // Validate required fields
                if (newFirstName.isEmpty() || newLastName.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        null, 
                        "<html><div style='font-family:Segoe UI;'>First name and last name cannot be empty</div></html>", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE
                    );
                    closeCurrentWindow();
                    return;
                }
                
                // Validate credit card info (only if any field was filled)
                if (!newCardNumber.isEmpty() || !newCardExpiry.equals("MM/YY") || !newCardCcv.isEmpty()) {
                    if (!newCardExpiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                        JOptionPane.showMessageDialog(
                            null, 
                            "<html><div style='font-family:Segoe UI;'>Invalid expiry date format (MM/YY)</div></html>", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE
                        );
                        closeCurrentWindow();
                        return;
                    }
                    if (!newCardCcv.matches("\\d{3}")) {
                        JOptionPane.showMessageDialog(
                            null, 
                            "<html><div style='font-family:Segoe UI;'>CCV must be 3 digits</div></html>", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE
                        );
                        closeCurrentWindow();
                        return;
                    }
                    if (!newCardNumber.matches("\\d{13,19}")) {
                        JOptionPane.showMessageDialog(
                            null, 
                            "<html><div style='font-family:Segoe UI;'>Card number must be 13-19 digits</div></html>", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE
                        );
                        closeCurrentWindow();
                        return;
                    }
                }
                
                // Update profile (set car info to null)
                currentUser.updateProfile(
                    newFirstName,
                    newLastName,
                    newCardNumber.isEmpty() ? null : newCardNumber,
                    newCardExpiry.equals("MM/YY") ? null : newCardExpiry,
                    newCardCcv.isEmpty() ? null : newCardCcv,
                    null,  // car brand
                    null   // car plate
                );
                
                JOptionPane.showMessageDialog(
                    null, 
                    "<html><div style='font-family:Segoe UI;'>Profile updated successfully!</div></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }

    private static void upgradeToDeluxe() {
        if (currentUser.getUserType().equals("Essential")) {
            int confirm = JOptionPane.showConfirmDialog(
                null, 
                "<html><div style='font-family:Segoe UI;'>" +
                "Upgrading to Deluxe costs <b>2000 THB</b>.<br>" +
                "Your current balance: <b>" + String.format("%.2f", currentUser.getBalance()) + " THB</b><br><br>" +
                "Confirm upgrade?</div></html>", 
                "Upgrade to Deluxe", 
                JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) {
                closeCurrentWindow();
                return;
            }
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (currentUser.getBalance() >= 2000) {
                    currentUser.setBalance(currentUser.getBalance() - 2000);
                    currentUser.setUserType("Deluxe");
                    showSuccessMessage("Upgraded to Deluxe successfully! Remaining balance: " + 
                 String.format("%.2f", currentUser.getBalance()) + " THB");
                } else {
                    showErrorMessage("Insufficient balance to upgrade to Deluxe.");
                    closeCurrentWindow();
                }
            }
        } else {
            showErrorMessage("Your account is already Deluxe.");
        }
        
    }

    // Helper methods
    private static JPanel createStyledPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panel;
    }
    
private static JButton createStyledButton(String text) {
    JButton button = new JButton(text);
    button.setBackground(PRIMARY_COLOR);  // สีพื้นหลังปุ่ม (สีน้ำเงินเดิม)
    button.setForeground(Color.BLACK);    // เปลี่ยนสีตัวอักษรจาก Color.WHITE เป็น Color.BLACK
    button.setFocusPainted(false);
    button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    return button;
}
    
    private static void addFormField(JPanel panel, String label, JComponent field) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(jLabel);
        panel.add(field);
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
    private static void closeCurrentWindow() {
        Window activeWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        if (activeWindow != null) {
            activeWindow.dispose();
        }
    }
    
    private static void showNewWindow(Runnable action) {
        SwingUtilities.invokeLater(() -> {
            closeCurrentWindow();
            action.run();
        });
    }
}