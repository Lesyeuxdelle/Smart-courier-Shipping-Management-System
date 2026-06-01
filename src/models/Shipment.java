package models;

import DB.DBConnection;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Shipment {

    private int orderId;
    private String oldTrackingNumber;
    private String trackingNumber;
    private Date shipDate;
    private Date estimatedDate;
    private String status;
    private String type;
    private String deliveryType;
    private String transport;
    private String priority;
    private double deliveryFee;
    private String currency;

    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setOldTrackingNumber(String oldTrackingNumber) { this.oldTrackingNumber = oldTrackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public void setShipDate(Date shipDate) { this.shipDate = shipDate; }
    public void setEstimatedDate(Date estimatedDate) { this.estimatedDate = estimatedDate; }

    public void setStatus(String status) {
        this.status = status.toLowerCase().trim();
    }

    public void setType(String type) {
        this.type = type.toLowerCase().trim();
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType.toLowerCase().trim();
    }

    public void setTransport(String transport) {
        this.transport = transport.toLowerCase().trim();
    }

    public void setPriority(String priority) {
        this.priority = priority.toLowerCase().trim();
    }

    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public void setCurrency(String currency) {
        this.currency = currency.toUpperCase().trim();
    }

    private String validate() {

        if (orderId <= 0) {
            return "please enter order id.";
        }

        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            return "please enter tracking number.";
        }

        if (shipDate == null) {
            return "please choose ship date.";
        }

        if (estimatedDate == null) {
            return "please choose estimated date.";
        }

        if (status == null || status.trim().isEmpty()) {
            return "please select status.";
        }

        if (type == null || type.trim().isEmpty()) {
            return "please select shipment type.";
        }

        if (deliveryType == null || deliveryType.trim().isEmpty()) {
            return "please select delivery type.";
        }

        if (transport == null || transport.trim().isEmpty()) {
            return "please select transport.";
        }

        if (priority == null || priority.trim().isEmpty()) {
            return "please select priority.";
        }

        if (deliveryFee < 0) {
            return "delivery fee cannot be negative.";
        }

        if (currency == null || currency.trim().isEmpty()) {
            return "please select currency.";
        }

        if (type.equals("external") && transport.equals("none")) {
            return "external shipment needs transport method.";
        }

        return null;
    }

    private boolean duplicateShipment() {

        if (oldTrackingNumber == null) {
            oldTrackingNumber = "";
        }

        return DuplicateChecker.exists(
                "select shipment_id from shipments where (tracking_number=? or order_id=?) and tracking_number<>?",
                trackingNumber,
                orderId,
                oldTrackingNumber
        );
    }

    public void addShipment() {

        oldTrackingNumber = "";

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateShipment()) {
                JOptionPane.showMessageDialog(null, "This shipment already exists.");
                con.close();
                return;
            }

            String sql = "insert into shipments(order_id, tracking_number, ship_date, estimated_delivery, shipment_status, shipment_type, delivery_type, transport_method, priority_level, delivery_fee, fee_currency) values(?,?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setString(2, trackingNumber.trim());
            pst.setDate(3, new java.sql.Date(shipDate.getTime()));
            pst.setDate(4, new java.sql.Date(estimatedDate.getTime()));
            pst.setString(5, status);
            pst.setString(6, type);
            pst.setString(7, deliveryType);

            if (transport.equals("none")) {
                pst.setNull(8, Types.VARCHAR);
            } else {
                pst.setString(8, transport);
            }

            pst.setString(9, priority);
            pst.setDouble(10, deliveryFee);
            pst.setString(11, currency);

            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null,
                    "shipment created successfully!\ntracking number: " + trackingNumber);

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null,
                    "tracking number already exists or order id is wrong.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateShipment() {

        if (oldTrackingNumber == null || oldTrackingNumber.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please select a shipment from the table.");
            return;
        }

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateShipment()) {
                JOptionPane.showMessageDialog(null,
                        "Another shipment with this tracking number or order already exists.");
                con.close();
                return;
            }

            String sql = "update shipments set order_id=?, tracking_number=?, ship_date=?, estimated_delivery=?, shipment_status=?, shipment_type=?, delivery_type=?, transport_method=?, priority_level=?, delivery_fee=?, fee_currency=? where tracking_number=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setString(2, trackingNumber.trim());
            pst.setDate(3, new java.sql.Date(shipDate.getTime()));
            pst.setDate(4, new java.sql.Date(estimatedDate.getTime()));
            pst.setString(5, status);
            pst.setString(6, type);
            pst.setString(7, deliveryType);

            if (transport.equals("none")) {
                pst.setNull(8, Types.VARCHAR);
            } else {
                pst.setString(8, transport);
            }

            pst.setString(9, priority);
            pst.setDouble(10, deliveryFee);
            pst.setString(11, currency);
            pst.setString(12, oldTrackingNumber);

            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "shipment updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteShipment() {

        if (oldTrackingNumber == null || oldTrackingNumber.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please select a shipment from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this shipment?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from shipments where tracking_number=?"
            );

            pst.setString(1, oldTrackingNumber);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "shipment deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllShipments(DefaultTableModel model) {

        try {
            Connection con = DBConnection.connect();

            String sql = "select order_id, tracking_number, ship_date, estimated_delivery, shipment_status, shipment_type, delivery_type, ifnull(transport_method,'none') as transport_method, priority_level, delivery_fee, fee_currency from shipments";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("order_id"),
                    rs.getString("tracking_number"),
                    rs.getDate("ship_date"),
                    rs.getDate("estimated_delivery"),
                    rs.getString("shipment_status"),
                    rs.getString("shipment_type"),
                    rs.getString("delivery_type"),
                    rs.getString("transport_method"),
                    rs.getString("priority_level"),
                    rs.getDouble("delivery_fee"),
                    rs.getString("fee_currency")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "error loading shipments: " + e.getMessage());
        }
    }

    public void loadShipmentCards(JLabel total, JLabel shipped, JLabel delivered, JLabel cancelled) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from shipments");
            rs = pst.executeQuery();
            if (rs.next()) {
                total.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from shipments where shipment_status='shipped'");
            rs = pst.executeQuery();
            if (rs.next()) {
                shipped.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from shipments where shipment_status='delivered'");
            rs = pst.executeQuery();
            if (rs.next()) {
                delivered.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from shipments where shipment_status='cancelled'");
            rs = pst.executeQuery();
            if (rs.next()) {
                cancelled.setText(rs.getString(1));
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "error loading shipment cards: " + e.getMessage());
        }
    }
}