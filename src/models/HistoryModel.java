package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.JLabel;
import javax.swing.JTextArea;

public class HistoryModel {

    private int count(String sql) {
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int value = rs.getInt(1);
                con.close();
                return value;
            }

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }

        return 0;
    }

    public void loadCards(JLabel orders, JLabel shipments, JLabel payments, JLabel tracking) {
        orders.setText(String.valueOf(count("select count(*) from orders")));
        shipments.setText(String.valueOf(count("select count(*) from shipments")));
        payments.setText(String.valueOf(count("select count(*) from payments")));
        tracking.setText(String.valueOf(count("select count(*) from tracking_updates")));
    }

    public void loadRecentOrders(JTextArea area) {
        area.setText("");

        try {
            Connection con = DBConnection.connect();

            String sql = "select order_id, order_status, order_date from orders order by order_date desc limit 5";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                area.append("• Order #" + rs.getInt("order_id")
                        + " - " + rs.getString("order_status")
                        + " - " + rs.getDate("order_date") + "\n");
            }

            con.close();

        } catch (Exception e) {
            area.setText("Error loading orders history.");
        }
    }

    public void loadRecentShipments(JTextArea area) {
        area.setText("");

        try {
            Connection con = DBConnection.connect();

            String sql = "select tracking_number, shipment_status, ship_date from shipments order by ship_date desc limit 5";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                area.append("• " + rs.getString("tracking_number")
                        + " - " + rs.getString("shipment_status")
                        + " - " + rs.getDate("ship_date") + "\n");
            }

            con.close();

        } catch (Exception e) {
            area.setText("Error loading shipments history.");
        }
    }

    public void loadRecentPayments(JTextArea area) {
        area.setText("");

        try {
            Connection con = DBConnection.connect();

            String sql = "select transaction_reference, amount, payment_currency, payment_status, payment_date "
                    + "from payments order by payment_date desc limit 5";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                area.append("• " + rs.getString("transaction_reference")
                        + " - " + rs.getString("payment_status")
                        + " - " + rs.getDouble("amount")
                        + " " + rs.getString("payment_currency") + "\n");
            }

            con.close();

        } catch (Exception e) {
            area.setText("Error loading payments history.");
        }
    }

    public void loadTimeline(JTextArea area) {
        area.setText("");

        try {
            Connection con = DBConnection.connect();

            String sql = "select shipment_id, location, status, update_date, remarks "
                    + "from tracking_updates order by update_date desc limit 8";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                area.append("• Shipment #" + rs.getInt("shipment_id")
                        + " | " + rs.getString("status")
                        + " | " + rs.getString("location")
                        + " | " + rs.getDate("update_date") + "\n");

                if (rs.getString("remarks") != null) {
                    area.append("  " + rs.getString("remarks") + "\n");
                }
            }

            con.close();

        } catch (Exception e) {
            area.setText("Error loading system activity.");
        }
    }
}