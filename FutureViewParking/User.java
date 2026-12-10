import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {
    private final String username;
    private String password;
    private String phone;
    private String firstName;
    private String lastName;
    private String userType; // "Essential" หรือ "Deluxe"
    private double balance;
    private final List<Reservation> reservationHistory;
    
    // ข้อมูลบัตรเครดิต
    private String creditCardNumber;
    private String creditCardExpiry;
    private String creditCardCcv;
    
    // ข้อมูลรถ
    private String carBrand;
    private String carPlate;

    /**
     * Constructor สำหรับสร้างผู้ใช้ใหม่
     * param username ชื่อผู้ใช้ (ต้องไม่เป็น null หรือว่างเปล่า)
     * param password รหัสผ่าน (ต้องไม่เป็น null หรือว่างเปล่า, อย่างน้อย 6 ตัวอักษร)
     * param phone หมายเลขโทรศัพท์ (ต้องไม่เป็น null)
     * param firstName ชื่อจริง (ต้องไม่เป็น null หรือว่างเปล่า)
     * param lastName นามสกุล (ต้องไม่เป็น null หรือว่างเปล่า)
     * param userType ประเภทผู้ใช้ ("Essential" หรือ "Deluxe")
     * throws IllegalArgumentException ถ้าข้อมูลไม่ถูกต้อง
     */
    public User(String username, String password, String phone, 
                String firstName, String lastName, String userType) {
        validateUsername(username);
        validatePassword(password);
        validateName(firstName, lastName);
        
        this.username = username;
        this.password = password;
        this.phone = phone != null ? phone : "";
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = validateUserType(userType);
        this.balance = (userType.equals("Deluxe")) ? 2000.0 : 0.0;
        this.reservationHistory = new ArrayList<>();
    }

    // ============ Validation Methods ============
    private void validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (username.length() < 4) {
            throw new IllegalArgumentException("Username must be at least 4 characters");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
    }

    private void validateName(String firstName, String lastName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
    }

    private String validateUserType(String userType) {
        if (!"Essential".equals(userType) && !"Deluxe".equals(userType)) {
            throw new IllegalArgumentException("User type must be either 'Essential' or 'Deluxe'");
        }
        return userType;
    }

    // ============ Core Methods ============
    /**
     * อัปเดตโปรไฟล์ผู้ใช้
     */
    public void updateProfile(String firstName, String lastName, 
                            String creditCardNumber, String creditCardExpiry, 
                            String creditCardCcv, String carBrand, String carPlate) {
        validateName(firstName, lastName);
        
        this.firstName = firstName;
        this.lastName = lastName;
        setCreditCardNumber(creditCardNumber);
        setCreditCardExpiry(creditCardExpiry);
        setCreditCardCcv(creditCardCcv);
        setCarBrand(carBrand);
        setCarPlate(carPlate);
    }

    /**
     * เพิ่มการจองใหม่
     */
    public void addReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        reservationHistory.add(reservation);
        reservation.startExpirationTimer();
    }

    public void cancelReservation(Reservation reservation) {
        if (reservation != null && reservationHistory.contains(reservation)) {
            reservation.cancelTimer();
            reservationHistory.remove(reservation);
        }
    }


    // ============ Getter Methods ============
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getPhone() { return phone; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getUserType() { return userType; }
    public double getBalance() { return balance; }
    
    /**
     * ได้รับประวัติการจองแบบไม่สามารถแก้ไขได้
     */
    public List<Reservation> getReservationHistory() {
        return Collections.unmodifiableList(reservationHistory);
    }
    
    // ============ Setter Methods ============
    public void setPassword(String password) {
        validatePassword(password);
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone : "";
    }

    public void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = balance;
    }

    public void setUserType(String userType) {
        this.userType = validateUserType(userType);
    }

    // ============ Credit Card Methods ============
    public String getCreditCardNumber() { return creditCardNumber; }
    public String getCreditCardExpiry() { return creditCardExpiry; }
    public String getCreditCardCcv() { return creditCardCcv; }

    public void setCreditCardNumber(String number) {
        if (number != null && !number.isEmpty()) {
            if (!number.matches("\\d{13,19}")) {
                throw new IllegalArgumentException("Card number must be 13-19 digits");
            }
            this.creditCardNumber = number;
        } else {
            this.creditCardNumber = null;
        }
    }

    public void setCreditCardExpiry(String expiry) {
        if (expiry != null && !expiry.isEmpty()) {
            if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                throw new IllegalArgumentException("Expiry must be in MM/YY format");
            }
            this.creditCardExpiry = expiry;
        } else {
            this.creditCardExpiry = null;
        }
    }

    public void setCreditCardCcv(String ccv) {
        if (ccv != null && !ccv.isEmpty()) {
            if (!ccv.matches("\\d{3}")) {
                throw new IllegalArgumentException("CCV must be 3 digits");
            }
            this.creditCardCcv = ccv;
        } else {
            this.creditCardCcv = null;
        }
    }

    /**
     * ตรวจสอบว่ามีข้อมูลบัตรเครดิตครบถ้วนหรือไม่
     */
    public boolean hasCompleteCreditCardInfo() {
        return creditCardNumber != null && 
               creditCardExpiry != null && 
               creditCardCcv != null;
    }

    // ============ Car Methods ============
    public String getCarBrand() { return carBrand; }
    public String getCarPlate() { return carPlate; }

    public void setCarBrand(String brand) {
        if (brand != null && brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Car brand cannot be empty");
        }
        this.carBrand = brand;
    }

    public void setCarPlate(String plate) {
        if (plate != null && plate.trim().isEmpty()) {
            throw new IllegalArgumentException("Car plate cannot be empty");
        }
        this.carPlate = plate != null ? plate.toUpperCase() : null;
    }

    // ============ Business Logic Methods ============
    /**
     * อัปเกรดเป็นบัญชี Deluxe
     * param cost ค่าใช้จ่ายในการอัปเกรด
     * return true ถ้าอัปเกรดสำเร็จ
     * throws IllegalStateException ถ้ามียอดเงินไม่พอหรือเป็นบัญชี Deluxe อยู่แล้ว
     */
    public boolean upgradeToDeluxe(double cost) {
        if ("Deluxe".equals(userType)) {
            throw new IllegalStateException("Account is already Deluxe");
        }
        if (balance < cost) {
            throw new IllegalStateException("Insufficient balance for upgrade");
        }
        
        this.balance -= cost;
        this.userType = "Deluxe";
        return true;
    }

    /**
     * เติมเงินเข้าบัญชี
     * param amount จำนวนเงินที่จะเติม
     * throws IllegalArgumentException ถ้าจำนวนเงินไม่ถูกต้อง
     */
    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Top-up amount must be positive");
        }
        if (amount > 10000) {
            throw new IllegalArgumentException("Maximum top-up amount is 10,000 THB");
        }
        this.balance += amount;
    }

    @Override
    public String toString() {
        return "User{" +
               "username='" + username + '\'' +
               ", firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", userType='" + userType + '\'' +
               ", balance=" + balance +
               '}';
    }

    
}