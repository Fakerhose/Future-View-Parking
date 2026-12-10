import java.awt.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String label;
    private boolean isPushed;
    private User currentUser;
    private JTable table;
    private int currentRow; // Track the current row

    public ButtonEditor(JCheckBox checkBox, User user) {
        super(checkBox);
        this.currentUser = user;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        this.table = table;
        this.currentRow = row; // Store the row when editing starts
        label = (value == null) ? "" : value.toString();
        button.setText(label);
        isPushed = true;
        return button;
    }

public Object getCellEditorValue() {
    if (isPushed) {
        int response = JOptionPane.showConfirmDialog(
            null,
            "Are you sure you want to cancel this reservation?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );

        if (response == JOptionPane.YES_OPTION) {
            int modelRow = table.convertRowIndexToModel(currentRow);
            Reservation reservation = currentUser.getReservationHistory().get(modelRow);
            
            // เรียกใช้ ParkingMap เดียวกันที่ใช้ในระบบ
            ParkingApp.getParkingMap().releaseSpot(reservation.getSpot());
            
            currentUser.cancelReservation(reservation);
            ((AbstractTableModel)table.getModel()).fireTableDataChanged();
            
            // แสดงข้อความยืนยัน
            JOptionPane.showMessageDialog(
                null,
                "Reservation has been cancelled successfully!",
                "Cancellation Confirmed",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
    isPushed = false;
    return label;
}
}