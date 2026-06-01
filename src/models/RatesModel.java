
package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RatesModel {

    // STORES

    public void showStores(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();
            ResultSet rs = con.createStatement().executeQuery(
                "select store_id, store_name, phone, email, city, country from stores"
            );

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("store_id"),
                    rs.getString("store_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("city"),
                    rs.getString("country")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading branches: " + e.getMessage());
        }
    }

    public void addStore(String name, String phone, String email, String city, String country) {
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || city.isEmpty() || country.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please fill all branch fields.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "insert into stores(store_name, phone, email, city, country) values(?,?,?,?,?)"
            );

            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, email);
            pst.setString(4, city);
            pst.setString(5, country);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "branch added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateStore(int id, String name, String phone, String email, String city, String country) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select a branch first.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "update stores set store_name=?, phone=?, email=?, city=?, country=? where store_id=?"
            );

            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, email);
            pst.setString(4, city);
            pst.setString(5, country);
            pst.setInt(6, id);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "branch updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteStore(int id) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select a branch first.");
            return;
        }

        int yes = JOptionPane.showConfirmDialog(null, "delete this branch?", "confirm", JOptionPane.YES_NO_OPTION);

        if (yes != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from stores where store_id=?");
            pst.setInt(1, id);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "branch deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    // INTERNAL RATES 

    public void showInternalRates(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            ResultSet rs = con.createStatement().executeQuery(
                "select rate_id, origin_city, dest_city, min_weight_kg, max_weight_kg, delivery_fee, currency from internal_rates"
            );

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("rate_id"),
                    rs.getString("origin_city"),
                    rs.getString("dest_city"),
                    rs.getDouble("min_weight_kg"),
                    rs.getDouble("max_weight_kg"),
                    rs.getDouble("delivery_fee"),
                    rs.getString("currency")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading city prices: " + e.getMessage());
        }
    }

    public void addInternalRate(String origin, String dest, double min, double max, double fee, String currency) {
        if (origin.isEmpty() || dest.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please enter origin and destination city.");
            return;
        }

        if (max <= min) {
            JOptionPane.showMessageDialog(null, "max weight must be bigger than min weight.");
            return;
        }

        if (fee < 0) {
            JOptionPane.showMessageDialog(null, "fee cannot be negative.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "insert into internal_rates(origin_city, dest_city, min_weight_kg, max_weight_kg, delivery_fee, currency) values(?,?,?,?,?,?)"
            );

            pst.setString(1, origin);
            pst.setString(2, dest);
            pst.setDouble(3, min);
            pst.setDouble(4, max);
            pst.setDouble(5, fee);
            pst.setString(6, currency);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "city price added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateInternalRate(int id, String origin, String dest, double min, double max, double fee, String currency) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select city price first.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "update internal_rates set origin_city=?, dest_city=?, min_weight_kg=?, max_weight_kg=?, delivery_fee=?, currency=? where rate_id=?"
            );

            pst.setString(1, origin);
            pst.setString(2, dest);
            pst.setDouble(3, min);
            pst.setDouble(4, max);
            pst.setDouble(5, fee);
            pst.setString(6, currency);
            pst.setInt(7, id);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "city price updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteInternalRate(int id) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select city price first.");
            return;
        }

        int yes = JOptionPane.showConfirmDialog(null, "delete this city price?", "confirm", JOptionPane.YES_NO_OPTION);

        if (yes != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from internal_rates where rate_id=?");
            pst.setInt(1, id);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "city price deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    // EXTERNAL RATES 

    public void showExternalRates(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            ResultSet rs = con.createStatement().executeQuery(
                "select rate_id, origin_country, dest_country, transport_method, min_weight_kg, max_weight_kg, delivery_fee, currency from external_rates"
            );

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("rate_id"),
                    rs.getString("origin_country"),
                    rs.getString("dest_country"),
                    rs.getString("transport_method"),
                    rs.getDouble("min_weight_kg"),
                    rs.getDouble("max_weight_kg"),
                    rs.getDouble("delivery_fee"),
                    rs.getString("currency")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading country prices: " + e.getMessage());
        }
    }

    public void addExternalRate(String origin, String dest, String transport, double min, double max, double fee, String currency) {
        if (origin.isEmpty() || dest.isEmpty()) {
            JOptionPane.showMessageDialog(null, "please enter origin and destination country.");
            return;
        }

        if (max <= min) {
            JOptionPane.showMessageDialog(null, "max weight must be bigger than min weight.");
            return;
        }

        if (fee < 0) {
            JOptionPane.showMessageDialog(null, "fee cannot be negative.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "insert into external_rates(origin_country, dest_country, transport_method, min_weight_kg, max_weight_kg, delivery_fee, currency) values(?,?,?,?,?,?,?)"
            );

            pst.setString(1, origin);
            pst.setString(2, dest);
            pst.setString(3, transport);
            pst.setDouble(4, min);
            pst.setDouble(5, max);
            pst.setDouble(6, fee);
            pst.setString(7, currency);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "country price added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateExternalRate(int id, String origin, String dest, String transport, double min, double max, double fee, String currency) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select country price first.");
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                "update external_rates set origin_country=?, dest_country=?, transport_method=?, min_weight_kg=?, max_weight_kg=?, delivery_fee=?, currency=? where rate_id=?"
            );

            pst.setString(1, origin);
            pst.setString(2, dest);
            pst.setString(3, transport);
            pst.setDouble(4, min);
            pst.setDouble(5, max);
            pst.setDouble(6, fee);
            pst.setString(7, currency);
            pst.setInt(8, id);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "country price updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteExternalRate(int id) {
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "please select country price first.");
            return;
        }

        int yes = JOptionPane.showConfirmDialog(null, "delete this country price?", "confirm", JOptionPane.YES_NO_OPTION);

        if (yes != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from external_rates where rate_id=?");
            pst.setInt(1, id);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "country price deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }
}