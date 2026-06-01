package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Parcel {

    private int parcelId;
    private int orderId;
    private String description;
    private double weight;
    private String unit;
    private String fragile;
    private double declaredValue;
    private String currency;
    private int quantity;

    public void setParcelId(int parcelId) { this.parcelId = parcelId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setDescription(String description) { this.description = description; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setFragile(String fragile) { this.fragile = fragile; }
    public void setDeclaredValue(double declaredValue) { this.declaredValue = declaredValue; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    private String validate() {
        if (orderId <= 0) return "please enter valid order id.";
        if (description == null || description.trim().isEmpty()) return "please enter parcel description.";
        if (weight <= 0) return "weight must be more than zero.";
        if (unit == null || unit.trim().isEmpty()) return "please select weight unit.";
        if (fragile == null || fragile.trim().isEmpty()) return "please select fragile value.";
        if (declaredValue < 0) return "declared value cannot be negative.";
        if (currency == null || currency.trim().isEmpty()) return "please select currency.";
        if (quantity <= 0) return "quantity must be more than zero.";
        return null;
    }
    private boolean duplicateParcel() {
    return DuplicateChecker.exists(
            "select parcel_id from parcels where order_id=? and lower(description)=lower(?) and weight=? and quantity=?",
            orderId,
            description,
            weight,
            quantity
    );
}

    public void addParcel() {
        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateParcel()) {
    JOptionPane.showMessageDialog(null, "This parcel already exists.");
    return;
}
            
            String sql = "insert into parcels(order_id, description, weight, weight_unit, fragile, declared_value, value_currency, quantity) values(?,?,?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setString(2, description.trim());
            pst.setDouble(3, weight);
            pst.setString(4, unit.trim());
            pst.setString(5, fragile.trim());
            pst.setDouble(6, declaredValue);
            pst.setString(7, currency.trim());
            pst.setInt(8, quantity);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "parcel added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "order id does not exist.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateParcel() {
        if (parcelId == 0) {
            JOptionPane.showMessageDialog(null, "please select a parcel from the table.");
            return;
        }

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "update parcels set order_id=?, description=?, weight=?, weight_unit=?, fragile=?, declared_value=?, value_currency=?, quantity=? where parcel_id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, orderId);
            pst.setString(2, description.trim());
            pst.setDouble(3, weight);
            pst.setString(4, unit.trim());
            pst.setString(5, fragile.trim());
            pst.setDouble(6, declaredValue);
            pst.setString(7, currency.trim());
            pst.setInt(8, quantity);
            pst.setInt(9, parcelId);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "parcel updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteParcel() {
        if (parcelId == 0) {
            JOptionPane.showMessageDialog(null, "please select a parcel from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "delete this parcel?", "confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from parcels where parcel_id=?");
            pst.setInt(1, parcelId);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "parcel deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllParcels(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            String sql = "select parcel_id, order_id, description, weight, weight_unit, fragile, declared_value, value_currency, quantity from parcels";
            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("parcel_id"),
                    rs.getInt("order_id"),
                    rs.getString("description"),
                    rs.getDouble("weight"),
                    rs.getString("weight_unit"),
                    rs.getString("fragile"),
                    rs.getDouble("declared_value"),
                    rs.getString("value_currency"),
                    rs.getInt("quantity")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading parcels: " + e.getMessage());
        }
    }

    public void loadParcelCards(JLabel total, JLabel fragileLabel, JLabel heavy) {
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from parcels");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

      pst = con.prepareStatement("select count(*) from parcels where lower(fragile)='yes' or lower(fragile)='y'");
            rs = pst.executeQuery();
            if (rs.next()) fragileLabel.setText(rs.getString(1));

        pst = con.prepareStatement("select count(*) from parcels where weight >= 7");
            rs = pst.executeQuery();
            if (rs.next()) heavy.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading parcel cards: " + e.getMessage());
        }
    }
}