import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class PaymentScreen {
    JFrame f;
    int busId, seatNo, userId;
    double amount;

    // Constructor lo details teeskuntunnam
    public PaymentScreen(int busId, int seatNo, int userId, double amount) {
        this.busId = busId;
        this.seatNo = seatNo;
        this.userId = userId;
        this.amount = amount;

        f = new JFrame("Payment Gateway");
        f.setSize(400, 450);
        f.setLayout(null);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Heading
        JLabel title = new JLabel("Payment Details");
        title.setBounds(120, 20, 200, 30);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        f.add(title);

        // Display Amount
        JLabel amtLabel = new JLabel("Total Amount: Rs. " + amount);
        amtLabel.setBounds(50, 60, 300, 30);
        amtLabel.setFont(new Font("Arial", Font.BOLD, 14));
        amtLabel.setForeground(Color.BLUE);
        f.add(amtLabel);

        // Payment Mode Selection
        JLabel modeLabel = new JLabel("Select Payment Mode:");
        modeLabel.setBounds(50, 100, 150, 30);
        f.add(modeLabel);

        JRadioButton r1 = new JRadioButton("Credit/Debit Card");
        JRadioButton r2 = new JRadioButton("UPI (GPay/PhonePe)");
        r1.setBounds(50, 130, 150, 30);
        r2.setBounds(200, 130, 150, 30);
        ButtonGroup bg = new ButtonGroup();
        bg.add(r1); bg.add(r2);
        r1.setSelected(true); // Default Card select ayyi untundi
        f.add(r1); f.add(r2);

        // Card Details Fields
        JLabel cardLabel = new JLabel("Card Number:");
        cardLabel.setBounds(50, 170, 100, 30);
        f.add(cardLabel);
        JTextField cardField = new JTextField();
        cardField.setBounds(150, 170, 200, 30);
        f.add(cardField);

        JLabel cvvLabel = new JLabel("CVV:");
        cvvLabel.setBounds(50, 210, 50, 30);
        f.add(cvvLabel);
        JPasswordField cvvField = new JPasswordField();
        cvvField.setBounds(100, 210, 50, 30);
        f.add(cvvField);

        // Pay Button
        JButton payBtn = new JButton("Pay Now");
        payBtn.setBounds(120, 270, 150, 40);
        payBtn.setBackground(new Color(34, 139, 34)); // Green
        payBtn.setForeground(Color.WHITE);
        f.add(payBtn);

        // --- PAYMENT LOGIC ---
        payBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Validation (Empty ga undakudadhu)
                if(cardField.getText().isEmpty() || new String(cvvField.getPassword()).isEmpty()) {
                    JOptionPane.showMessageDialog(f, "Please enter payment details!");
                    return;
                }

                // Simulate Processing
                try {
                    // Payment Success Message
                    JOptionPane.showMessageDialog(f, "Payment Processing...");
                    Thread.sleep(1000); // 1 second wait (Simulation)
                    
                    // Call Booking Function
                    confirmBooking();

                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        f.setVisible(true);
    }

    // --- FINAL BOOKING LOGIC (Database Insert) ---
    private void confirmBooking() {
        try {
            Connection con = DBConnection.getConnection();
            
            // Check availability again (Safety)
            PreparedStatement check = con.prepareStatement("SELECT * FROM bookings WHERE bus_id=? AND seat_no=?");
            check.setInt(1, busId);
            check.setInt(2, seatNo);
            if(check.executeQuery().next()) {
                JOptionPane.showMessageDialog(f, "Transaction Failed! Seat just got booked by someone else.");
                return;
            }

            // Insert Booking
            String q = "INSERT INTO bookings (user_id, bus_id, seat_no, booking_date) VALUES (?, ?, ?, NOW())";
            PreparedStatement pst = con.prepareStatement(q);
            pst.setInt(1, userId);
            pst.setInt(2, busId);
            pst.setInt(3, seatNo);
            
            int k = pst.executeUpdate();
            if(k > 0) {
                JOptionPane.showMessageDialog(f, "Payment Successful! \nTicket Booked for Seat: " + seatNo);
                f.dispose(); // Close Payment Screen
            }
        } catch(Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(f, "Payment Failed due to System Error.");
        }
    }
}