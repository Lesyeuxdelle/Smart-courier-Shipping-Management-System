package models;

import DB.DBConnection;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Assignment {

    private int assignmentId;
    private int shipmentId;
    private int agentId;
    private Date assignedDate;
    private String status;

    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
    public void setShipmentId(int shipmentId) { this.shipmentId = shipmentId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }
    public void setAssignedDate(Date assignedDate) { this.assignedDate = assignedDate; }
    public void setStatus(String status) { this.status = status; }

    private String validate() {
        if (shipmentId <= 0) return "please enter valid shipment id.";
        if (agentId <= 0) return "please enter valid agent id.";
        if (assignedDate == null) return "please choose assigned date.";
        return null;
    }
    
    private boolean duplicateAssignment() {
    return DuplicateChecker.exists(
            "select assignment_id from shipment_assignments where shipment_id=? and agent_id=? and assigned_date=?",
            shipmentId,
            agentId,
            new java.sql.Date(assignedDate.getTime())
    );
}

    public void addAssignment() {
        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();
            
            if (duplicateAssignment()) {
    JOptionPane.showMessageDialog(null, "This assignment already exists.");
    return;
}

            String sql = "insert into shipment_assignments(shipment_id, agent_id, assigned_date) values(?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, shipmentId);
            pst.setInt(2, agentId);
            pst.setDate(3, new java.sql.Date(assignedDate.getTime()));

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "assignment added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "shipment id or agent id does not exist.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateAssignment() {
        if (assignmentId == 0) {
            JOptionPane.showMessageDialog(null, "please select an assignment from the table.");
            return;
        }

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "update shipment_assignments set shipment_id=?, agent_id=?, assigned_date=? where assignment_id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, shipmentId);
            pst.setInt(2, agentId);
            pst.setDate(3, new java.sql.Date(assignedDate.getTime()));
            pst.setInt(4, assignmentId);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "assignment updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteAssignment() {
        if (assignmentId == 0) {
            JOptionPane.showMessageDialog(null, "please select an assignment from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "delete this assignment?", "confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("delete from shipment_assignments where assignment_id=?");
            pst.setInt(1, assignmentId);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "assignment deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllAssignments(DefaultTableModel model) {
        try {
            Connection con = DBConnection.connect();

            String sql = "select assignment_id, shipment_id, agent_id, assigned_date from shipment_assignments";
            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("assignment_id"),
                    rs.getInt("shipment_id"),
                    rs.getInt("agent_id"),
                    rs.getDate("assigned_date"),
                    "assigned"
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading assignments: " + e.getMessage());
        }
    }

    public void loadAssignmentCards(JLabel total, JLabel completed, JLabel cancelled) {
        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement("select count(*) from shipment_assignments");
            ResultSet rs = pst.executeQuery();

            if (rs.next()) total.setText(rs.getString(1));

            completed.setText("0");
            cancelled.setText("0");

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading assignment cards: " + e.getMessage());
        }
    }
}