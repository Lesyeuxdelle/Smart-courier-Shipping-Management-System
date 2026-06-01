package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Employee {

    private int employeeId;
    private String firstName;
    private String lastName;
    private String jobTitle;
    private String department;
    private double salary;
    private String status;

    public Employee() {
    }

    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setDepartment(String department) { this.department = department; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setStatus(String status) { this.status = status; }

    private String validate() {

        if (firstName == null || firstName.trim().isEmpty())
            return "please enter first name.";

        if (!firstName.matches("[A-Za-z ]+"))
            return "first name must contain letters only.";

        if (lastName == null || lastName.trim().isEmpty())
            return "please enter last name.";

        if (!lastName.matches("[A-Za-z ]+"))
            return "last name must contain letters only.";

        if (jobTitle == null || jobTitle.trim().isEmpty())
            return "please enter job title.";

        if (department == null || department.trim().isEmpty())
            return "please enter department.";

        if (salary < 0)
            return "please enter salary.";

        if (status == null || status.trim().isEmpty())
            return "please select status.";

        return null;
    }
    

    public void addEmployee() {

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();
            
            if (duplicateEmployee()) {
    JOptionPane.showMessageDialog(null,
            "This employee already exists.");
    return;
}

            String sql = "insert into employees(first_name, last_name, job_title, department, salary, status) values(?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, jobTitle.trim());
            pst.setString(4, department.trim());
            pst.setDouble(5, salary);
            pst.setString(6, status);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "employee added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateEmployee() {
        
        if (duplicateEmployee()) {
    JOptionPane.showMessageDialog(null,
            "Another employee with the same information already exists.");
    return;
}

        if (employeeId == 0) {
            JOptionPane.showMessageDialog(null, "please select an employee from the table.");
            return;
        }

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "update employees set first_name=?, last_name=?, job_title=?, department=?, salary=?, status=? where employee_id=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, jobTitle.trim());
            pst.setString(4, department.trim());
            pst.setDouble(5, salary);
            pst.setString(6, status);
            pst.setInt(7, employeeId);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "employee updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteEmployee() {

        if (employeeId == 0) {
            JOptionPane.showMessageDialog(null, "please select an employee from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this employee?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from employees where employee_id=?"
            );

            pst.setInt(1, employeeId);
            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "employee deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllEmployees(DefaultTableModel model) {

        try {
            Connection con = DBConnection.connect();

            String sql = "select employee_id, first_name, last_name, job_title, department, salary, status from employees";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("employee_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("job_title"),
                    rs.getString("department"),
                    rs.getDouble("salary"),
                    rs.getString("status")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading employees: " + e.getMessage());
        }
    }

    public void loadEmployeeCards(JLabel total, JLabel admins, JLabel agents, JLabel salaryLabel) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from employees");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from employees where system_role='admin' or system_role='superadmin'");
            rs = pst.executeQuery();
            if (rs.next()) admins.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from employees where lower(job_title) like '%agent%'");
            rs = pst.executeQuery();
            if (rs.next()) agents.setText(rs.getString(1));

            pst = con.prepareStatement("select sum(salary) from employees where status='active';");
            rs = pst.executeQuery();
            if (rs.next()) salaryLabel.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading employee cards: " + e.getMessage());
        }
    }
    private boolean duplicateEmployee() {

    return DuplicateChecker.exists(
        "select employee_id from employees "
        + "where first_name=? and last_name=? and job_title=? and employee_id<>?",
        firstName,
        lastName,
        jobTitle,
        employeeId
    );
}
}