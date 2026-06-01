package models;

import DB.DBConnection;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.sql.*;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class DashboardModel {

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

    private double sum(String sql) {
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double value = rs.getDouble(1);
                con.close();
                return value;
            }

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }

        return 0;
    }

    public void loadCards(JLabel orders, JLabel shipments, JLabel delivered, JLabel revenue) {
        orders.setText(String.valueOf(count("select count(*) from orders")));
        shipments.setText(String.valueOf(count("select count(*) from shipments")));

        delivered.setText(String.valueOf(
                count("select count(*) from shipments where lower(shipment_status)='delivered'")
        ));

        double totalRevenue = sum("select ifnull(sum(amount),0) from payments where lower(payment_status)='paid'");
        revenue.setText(String.format("%,.0f", totalRevenue));
    }

    public int[] shipmentChartData() {
        return new int[]{
            count("select count(*) from shipments where lower(shipment_status)='processing'"),
            count("select count(*) from shipments where lower(shipment_status)='shipped'"),
            count("select count(*) from shipments where lower(shipment_status)='in transit'"),
            count("select count(*) from shipments where lower(shipment_status)='delivered'"),
            count("select count(*) from shipments where lower(shipment_status)='cancelled'")
        };
    }

    public int[] paymentChartData() {
        return new int[]{
            count("select count(*) from payments where lower(payment_status)='paid'"),
            count("select count(*) from payments where lower(payment_status)='pending'"),
            count("select count(*) from payments where lower(payment_status)='failed'")
        };
    }

    public void loadActivity(JTextArea area) {
        area.setText("");

        area.append("• Total orders in system: " + count("select count(*) from orders") + "\n");
        area.append("• Processing shipments: " + count("select count(*) from shipments where lower(shipment_status)='processing'") + "\n");
        area.append("• Shipped shipments: " + count("select count(*) from shipments where lower(shipment_status)='shipped'") + "\n");
        area.append("• In transit shipments: " + count("select count(*) from shipments where lower(shipment_status)='in transit'") + "\n");
        area.append("• Delivered shipments: " + count("select count(*) from shipments where lower(shipment_status)='delivered'") + "\n");
        area.append("• Pending payments: " + count("select count(*) from payments where lower(payment_status)='pending'") + "\n");
    }

    public class BarChart extends JPanel {

        private String title;
        private String[] labels;
        private int[] values;
        private Color[] colors;

        public BarChart(String title, String[] labels, int[] values, Color[] colors) {
            this.title = title;
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            setBackground(new Color(25, 30, 48));
        }

        public void updateChart(int[] values) {
            this.values = values;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(title, 20, 25);

            int max = 1;

            for (int v : values) {
                if (v > max) {
                    max = v;
                }
            }

            int barWidth = 45;
            int gap = 35;
            int startX = 35;

            if (values.length == 3) {
                barWidth = 60;
                gap = 55;
                startX = 50;
            }

            int bottom = getHeight() - 35;

            for (int i = 0; i < values.length; i++) {
                int barHeight = (int) ((values[i] * 1.0 / max) * 135);
                int x = startX + i * (barWidth + gap);

                g2.setColor(colors[i]);
                g2.fillRoundRect(x, bottom - barHeight, barWidth, barHeight, 12, 12);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(String.valueOf(values[i]), x + 16, bottom - barHeight - 8);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString(labels[i], x - 3, bottom + 20);
            }
        }
    }
}