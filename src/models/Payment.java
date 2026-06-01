package models;

import DB.DBConnection;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Payment {

    private int orderId;
    private double amount;
    private String currency;
    private double exchangeRate;
    private String method;
    private String status;
    private Date paymentDate;
    private String transactionReference;
    private String oldReference;

    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCurrency(String currency) { this.currency = currency.trim(); }
    public void setExchangeRate(double exchangeRate) { this.exchangeRate = exchangeRate; }
    public void setMethod(String method) { this.method = method.trim(); }
    public void setStatus(String status) { this.status = status.trim(); }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public void setOldReference(String oldReference) { this.oldReference = oldReference; }

    private String validate() {
        if (orderId <= 0) return "please enter order id.";
        if (amount <= 0) return "amount must be more than zero.";
        if (currency == null || currency.isEmpty()) return "please select currency.";
        if (method == null || method.isEmpty()) return "please select payment method.";
        if (status == null || status.isEmpty()) return "please select payment status.";
        if (paymentDate == null) return "please choose payment date.";
        if (exchangeRate < 0) return "exchange rate cannot be negative.";

        return null;
    }

    private String makeReference() {
        return "PAY-" + System.currentTimeMillis();
    }

    public void addPayment() {
        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        if (transactionReference == null || transactionReference.trim().isEmpty()) {
            transactionReference = makeReference();
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "insert into payments(order_id, amount, payment_currency, exchange_rate, payment_method, payment_status, payment_date, transaction_reference) values(?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setDouble(2, amount);
            pst.setString(3, currency);

            if (exchangeRate == 0) {
                pst.setNull(4, Types.DECIMAL);
            } else {
                pst.setDouble(4, exchangeRate);
            }

            pst.setString(5, method);
            pst.setString(6, status);
            pst.setDate(7, new java.sql.Date(paymentDate.getTime()));
            pst.setString(8, transactionReference.trim());

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null,
                    "payment added successfully!\nreference: " + transactionReference);

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "order id is wrong or transaction reference already exists.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updatePayment() {
        if (oldReference == null || oldReference.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please select a payment from the table.");
            return;
        }

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "update payments set order_id=?, amount=?, payment_currency=?, exchange_rate=?, payment_method=?, payment_status=?, payment_date=?, transaction_reference=? where transaction_reference=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setDouble(2, amount);
            pst.setString(3, currency);

            if (exchangeRate == 0) {
                pst.setNull(4, Types.DECIMAL);
            } else {
                pst.setDouble(4, exchangeRate);
            }

            pst.setString(5, method);
            pst.setString(6, status);
            pst.setDate(7, new java.sql.Date(paymentDate.getTime()));
            pst.setString(8, transactionReference.trim());
            pst.setString(9, oldReference);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "payment updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deletePayment() {
        if (oldReference == null || oldReference.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please select a payment from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this payment?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from payments where transaction_reference=?"
            );

            pst.setString(1, oldReference);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "payment deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllPayments(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            String sql = "select order_id, amount, payment_currency, exchange_rate, payment_method, payment_status, payment_date, transaction_reference from payments";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("order_id"),
                    rs.getDouble("amount"),
                    rs.getString("payment_currency"),
                    rs.getDouble("exchange_rate"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    rs.getDate("payment_date"),
                    rs.getString("transaction_reference")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading payments: " + e.getMessage());
        }
    }

    public void loadPaymentCards(JLabel total, JLabel paid, JLabel pending, JLabel failed) {
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from payments");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from payments where payment_status='paid'");
            rs = pst.executeQuery();
            if (rs.next()) paid.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from payments where payment_status='pending'");
            rs = pst.executeQuery();
            if (rs.next()) pending.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from payments where payment_status='failed' or payment_status='refunded'");
            rs = pst.executeQuery();
            if (rs.next()) failed.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading payment cards: " + e.getMessage());
        }
    }
}