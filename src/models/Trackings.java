package models;

import DB.DBConnection;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Trackings {

    private int trackingId;
    private String trackingNumber;
    private String location;
    private String status;
    private Date updateDate;
    private String remarks;

    public Trackings() {
    }

    public void setTrackingId(int trackingId) { this.trackingId = trackingId; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public void setLocation(String location) { this.location = location; }
    public void setStatus(String status) { this.status = status; }
    public void setUpdateDate(Date updateDate) { this.updateDate = updateDate; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    private String validate() {

        if (trackingNumber == null || trackingNumber.trim().isEmpty())
            return "please enter tracking number.";

        if (location == null || location.trim().isEmpty())
            return "please enter location.";

        if (status == null || status.trim().isEmpty())
            return "please select status.";

        if (updateDate == null)
            return "please choose update date.";

        return null;
    }

    private int findShipmentId(Connection con) throws Exception {

        String sql = "select shipment_id from shipments where tracking_number=?";

        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, trackingNumber.trim());

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt("shipment_id");
        }

        return 0;
    }

    public void addTrackingUpdate() {

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            int shipmentId = findShipmentId(con);

            if (shipmentId == 0) {
                JOptionPane.showMessageDialog(null, "tracking number not found.");
                return;
            }

            String sql = "insert into tracking_updates(shipment_id, location, status, update_date, remarks) values(?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, shipmentId);
            pst.setString(2, location.trim());
            pst.setString(3, status);
            pst.setDate(4, new java.sql.Date(updateDate.getTime()));
            pst.setString(5, remarks);

            pst.executeUpdate();

            String updateSql = "update shipments set shipment_status=? where shipment_id=?";
            PreparedStatement pst2 = con.prepareStatement(updateSql);
            pst2.setString(1, status);
            pst2.setInt(2, shipmentId);
            pst2.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "tracking update added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateTrackingUpdate() {

        if (trackingId == 0) {
            JOptionPane.showMessageDialog(null, "please select a tracking update from the table.");
            return;
        }

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            int shipmentId = findShipmentId(con);

            if (shipmentId == 0) {
                JOptionPane.showMessageDialog(null, "tracking number not found.");
                return;
            }

            String sql = "update tracking_updates set shipment_id=?, location=?, status=?, update_date=?, remarks=? where tracking_id=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, shipmentId);
            pst.setString(2, location.trim());
            pst.setString(3, status);
            pst.setDate(4, new java.sql.Date(updateDate.getTime()));
            pst.setString(5, remarks);
            pst.setInt(6, trackingId);

            pst.executeUpdate();

            String updateSql = "update shipments set shipment_status=? where shipment_id=?";
            PreparedStatement pst2 = con.prepareStatement(updateSql);
            pst2.setString(1, status);
            pst2.setInt(2, shipmentId);
            pst2.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "tracking update updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteTrackingUpdate() {

        if (trackingId == 0) {
            JOptionPane.showMessageDialog(null, "please select a tracking update from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this tracking update?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from tracking_updates where tracking_id=?"
            );

            pst.setInt(1, trackingId);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "tracking update deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

public void getAllTracking(DefaultTableModel model) {

    try {
        Connection con = DBConnection.connect();

        String sql = "select tu.tracking_id, s.tracking_number, s.order_id, "
                + "tu.location, tu.status, tu.update_date, tu.remarks "
                + "from tracking_updates tu "
                + "join shipments s on tu.shipment_id = s.shipment_id "
                + "order by tu.update_date desc";

        PreparedStatement pst = con.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("tracking_id"),
                rs.getString("tracking_number"),
                rs.getInt("order_id"),
                rs.getString("location"),
                rs.getString("status"),
                rs.getDate("update_date"),
                rs.getString("remarks")
            });
        }

        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "error loading tracking: " + e.getMessage());
    }
}

    public void loadTrackingCards(JLabel total, JLabel transit, JLabel delivered, JLabel cancelled) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from shipments");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

          pst = con.prepareStatement("select count(*) from shipments where shipment_status='shipped' or shipment_status='in transit'");
            rs = pst.executeQuery();
            if (rs.next()) transit.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from shipments where shipment_status='delivered'");
            rs = pst.executeQuery();
            if (rs.next()) delivered.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from shipments where shipment_status='cancelled'");
            rs = pst.executeQuery();
            if (rs.next()) cancelled.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading tracking cards: " + e.getMessage());
        }
    }
    
    public void loadTrackingNumbers(JComboBox box) {
    try {
        Connection con = DBConnection.connect();

        String sql = "select tracking_number from shipments order by shipment_id desc";

        PreparedStatement pst = con.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        box.removeAllItems();

        while (rs.next()) {
            box.addItem(rs.getString("tracking_number"));
        }

        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "error loading tracking numbers: " + e.getMessage());
    }
}
}