package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Agent {

    private int agentId;
    private String firstName, lastName, phone, city, vehicleType, status, imagePath;

    public void setAgentId(int agentId) { this.agentId = agentId; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setCity(String city) { this.city = city; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public void setStatus(String status) { this.status = status; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    private String validate() {
        if (firstName == null || firstName.trim().isEmpty()) return "please enter first name.";
        if (lastName == null || lastName.trim().isEmpty()) return "please enter last name.";
        if (phone == null || phone.trim().isEmpty()) return "please enter phone.";
        if (city == null || city.trim().isEmpty()) return "please enter city.";
        if (vehicleType == null || vehicleType.trim().isEmpty()) return "please select vehicle type.";
        if (status == null || status.trim().isEmpty()) return "please select status.";
        return null;
    }

    private boolean duplicateAgent() {
        return DuplicateChecker.exists(
                "select agent_id from delivery_agents where phone=? and agent_id<>?",
                phone,
                agentId
        );
    }

    public void addAgent() {
        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateAgent()) {
                JOptionPane.showMessageDialog(null, "This agent already exists.");
                con.close();
                return;
            }

            String sql = "insert into delivery_agents(first_name,last_name,phone,vehicle_type,city,status,image_path) values(?,?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, phone.trim());
            pst.setString(4, vehicleType.trim());
            pst.setString(5, city.trim());
            pst.setString(6, status.trim());
            pst.setString(7, imagePath);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "agent added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateAgent() {
        if (agentId == 0) {
            JOptionPane.showMessageDialog(null, "please select an agent from the table.");
            return;
        }

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateAgent()) {
                JOptionPane.showMessageDialog(null, "another agent with the same phone already exists.");
                con.close();
                return;
            }

            String sql = "update delivery_agents set first_name=?, last_name=?, phone=?, vehicle_type=?, city=?, status=?, image_path=? where agent_id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, phone.trim());
            pst.setString(4, vehicleType.trim());
            pst.setString(5, city.trim());
            pst.setString(6, status.trim());
            pst.setString(7, imagePath);
            pst.setInt(8, agentId);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "agent updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteAgent() {
        if (agentId == 0) {
            JOptionPane.showMessageDialog(null, "please select an agent from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "delete this agent?", "confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from delivery_agents where agent_id=?");
            pst.setInt(1, agentId);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "agent deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllAgents(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            String sql = "select agent_id, first_name, last_name, phone, vehicle_type, city, status, image_path from delivery_agents";
            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("agent_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone"),
                    rs.getString("vehicle_type"),
                    rs.getString("city"),
                    rs.getString("status"),
                    rs.getString("image_path")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading agents: " + e.getMessage());
        }
    }

    public void loadAgentCards(JLabel total, JLabel available, JLabel busy, JLabel offDuty) {
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from delivery_agents");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from delivery_agents where lower(status)='available'");
            rs = pst.executeQuery();
            if (rs.next()) available.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from delivery_agents where lower(status)='busy'");
            rs = pst.executeQuery();
            if (rs.next()) busy.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from delivery_agents where lower(status)='off duty'");
            rs = pst.executeQuery();
            if (rs.next()) offDuty.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading agent cards: " + e.getMessage());
        }
    }
}   