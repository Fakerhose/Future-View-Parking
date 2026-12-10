import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.JOptionPane;

public class Reservation {
    private User user;
    private String spot;
    private int durationHours;
    private double cost;
    private String status;
    private String carBrand;
    private String carPlate;
    private Timer expirationTimer;
    private boolean isExtended;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private static final double EXTENSION_RATE = 15.0;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Reservation(User user, String spot, int durationHours, String carBrand, String carPlate) {
        this.user = user;
        this.spot = spot;
        this.durationHours = durationHours;
        this.carBrand = carBrand;
        this.carPlate = carPlate;
        this.startTime = LocalDateTime.now();
        this.endTime = this.startTime.plusHours(durationHours);
        this.cost = calculateCost();
        this.status = "Active";
        this.isExtended = false;
        
        if (!processPayment()) {
            throw new IllegalStateException(
                String.format("Payment failed! You need %.2f THB but only have %.2f THB", 
                cost, user.getBalance())
            );
        }
    }

    // Getters
    public String getSpot() { return spot; }
    public int getDurationHours() { return durationHours; }
    public double getCost() { return cost; }
    public String getStatus() { return status; }
    public String getCarBrand() { return carBrand; }
    public String getCarPlate() { return carPlate; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    
    // Formatted time getters
    public String getFormattedStartTime() { return startTime.format(TIME_FORMAT); }
    public String getFormattedEndTime() { return endTime.format(TIME_FORMAT); }
    public String getFormattedDateTimeRange() { 
        return startTime.format(DATE_TIME_FORMAT) + " to " + endTime.format(DATE_TIME_FORMAT); 
    }
    public String getRemainingTime() {
        if (LocalDateTime.now().isAfter(endTime)) {
            return "Expired";
        }
        long remainingMinutes = java.time.Duration.between(LocalDateTime.now(), endTime).toMinutes();
        return String.format("%d hrs %d mins", remainingMinutes/60, remainingMinutes%60);
    }

    public void setStatus(String status) { 
        this.status = status; 
    }

private double calculateCost() {
    // ถ้าเป็นผู้ใช้ Deluxe ไม่เสียเงิน
    if ("Deluxe".equals(user.getUserType())) {
        return 0.0;
    }
    // ผู้ใช้ Essential คำนวณตามปกติ
    return Math.max(0, (durationHours - 2)) * 10.0;
}

private boolean processPayment() {
    // ถ้าเป็นผู้ใช้ Deluxe ไม่ต้องหักเงิน
    if ("Deluxe".equals(user.getUserType())) {
        return true;
    }
    // ผู้ใช้ Essential ตรวจสอบยอดเงิน
    if (user.getBalance() >= cost) {
        user.setBalance(user.getBalance() - cost);
        return true;
    }
    return false;
}

    public void startExpirationTimer() {
        long durationMillis = durationHours * 60 * 60 * 1000;
        
        expirationTimer = new Timer();
        expirationTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!isExtended) {
                    showTimeAlert("Your parking time is ending in 15 minutes!", 
                                durationMillis - (15 * 60 * 1000));
                    showTimeAlert("Your parking time has expired!", durationMillis);
                }
            }
        }, durationMillis - (15 * 60 * 1000), durationMillis);
    }

    private void showTimeAlert(String message, long delay) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            Object[] options = {"Extend Time", "OK"};
            int choice = JOptionPane.showOptionDialog(
                null,
                "<html><div style='font-family:Segoe UI; padding:10px;'>" +
                "<h3>Parking Alert</h3>" +
                "<p>" + message + "</p>" +
                "<p>Spot: " + spot + "</p>" +
                "<p>Car: " + carBrand + " (" + carPlate + ")</p>" +
                "<p>Current Time: " + LocalDateTime.now().format(TIME_FORMAT) + "</p>" +
                "<p>End Time: " + getFormattedEndTime() + "</p>" +
                (message.contains("expired") ? "" : "<p>Remaining: " + getRemainingTime() + "</p>") +
                (message.contains("expired") ? "" : "<p>Current balance: " + 
                String.format("%.2f THB", user.getBalance()) + "</p>") +
                "</div></html>",
                "Parking Alert",
                message.contains("expired") ? JOptionPane.DEFAULT_OPTION : JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 0 && !message.contains("expired")) {
                extendParkingTime();
            }
        });
    }

    public void extendParkingTime() {
        String input = JOptionPane.showInputDialog(
            null,
            "<html><div style='font-family:Segoe UI;'>" +
            "<h3>Extend Parking Time</h3>" +
            "<p>Current End Time: " + getFormattedEndTime() + "</p>" +
            "<p>Current rate: " + EXTENSION_RATE + " THB per hour</p>" +
            "<p>Your balance: " + String.format("%.2f THB", user.getBalance()) + "</p>" +
            "<p>Enter additional hours (max 4):</p>" +
            "</div></html>",
            "Extend Parking",
            JOptionPane.QUESTION_MESSAGE
        );

        if (input != null && !input.isEmpty()) {
            try {
                int extraHours = Integer.parseInt(input);
                if (extraHours > 0 && extraHours <= 4) {
                    double cost = extraHours * EXTENSION_RATE;
                    if (user.getBalance() >= cost) {
                        user.setBalance(user.getBalance() - cost);
                        this.durationHours += extraHours;
                        this.endTime = this.endTime.plusHours(extraHours);
                        this.cost += cost;
                        this.isExtended = true;
                        
                        if (expirationTimer != null) {
                            expirationTimer.cancel();
                        }
                        startExpirationTimer();
                        
                        JOptionPane.showMessageDialog(
                            null,
                            "<html><div style='font-family:Segoe UI;'>" +
                            "<h3>Parking Extended</h3>" +
                            "<p>New End Time: " + getFormattedEndTime() + "</p>" +
                            "<p>Additional Time: " + extraHours + " hours</p>" +
                            "<p>Additional Cost: " + String.format("%.2f THB", cost) + "</p>" +
                            "<p>New Balance: " + String.format("%.2f THB", user.getBalance()) + "</p>" +
                            "</div></html>",
                            "Extension Confirmed",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        showErrorMessage("Insufficient balance to extend parking time");
                    }
                } else {
                    showErrorMessage("Please enter 1-4 hours");
                }
            } catch (NumberFormatException e) {
                showErrorMessage("Please enter a valid number");
            }
        }
    }

public void cancelTimer() {
    if (expirationTimer != null) {
        expirationTimer.cancel();
        expirationTimer = null;
    }
    // อัปเดตสถานะการจอง
    this.status = "Cancelled";
}

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
            null, 
            "<html><div style='font-family:Segoe UI; color:red;'>" + message + "</div></html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE
        );
    }

    @Override
    public String toString() {
        return String.format(
            "Spot: %s | Car: %s (%s) | Time: %s-%s | Duration: %d hrs | Cost: %.2f THB | Status: %s",
            spot, carBrand, carPlate, getFormattedStartTime(), getFormattedEndTime(), 
            durationHours, cost, status
        );
    }
}