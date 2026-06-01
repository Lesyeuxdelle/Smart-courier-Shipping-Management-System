package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.JOptionPane;

public class UserAccount {

    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phone;
    private String password;
    private String systemRole;

    public UserAccount() {
    }

    public String getFirstName() {
        return firstName;
    }

    public String getUsername() {
        return username;
    }

    public String getSystemRole() {
        return systemRole;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
    }

    public boolean checkSignupFields() {

        if (firstName == null || firstName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter first name");
            return false;
        }

        if (!firstName.trim().matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(null, "First name must contain letters only");
            return false;
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter last name");
            return false;
        }

        if (!lastName.trim().matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(null, "Last name must contain letters only");
            return false;
        }

        if (username == null || username.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter username");
            return false;
        }

        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter email");
            return false;
        }

        if (phone == null || phone.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter phone number");
            return false;
        }

        if (!phone.trim().matches("[0-9]+")) {
            JOptionPane.showMessageDialog(null, "Phone number must contain numbers only");
            return false;
        }

        if (password == null || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter password");
            return false;
        }

        return true;
    }

    public boolean signup() {

        if (checkSignupFields() == false) {
            return false;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "insert into employees(first_name, last_name, username, email, phone, password, job_title, department, salary, work_hours, system_role, status) values(?,?,?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, username.trim());
            pst.setString(4, email.trim());
            pst.setString(5, phone.trim());
            pst.setString(6, password.trim());
            pst.setString(7, "System Admin");
            pst.setString(8, "Administration");
            pst.setDouble(9, 0);
            pst.setInt(10, 0);
            pst.setString(11, systemRole);
            pst.setString(12, "active");

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "Account created successfully");
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "Username or email already exists");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
            return false;
        }
    }

    public boolean login() {

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            JOptionPane.showMessageDialog(null, "Please fill all the fields");
            return false;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "select first_name, system_role from employees  where (username=? or email=?) and password=? and system_role is not null and status='active'";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, username.trim());
            pst.setString(2, username.trim());
            pst.setString(3, password.trim());

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                firstName = rs.getString("first_name");
                systemRole = rs.getString("system_role");

                con.close();
                return true;
            } else {
                con.close();
                JOptionPane.showMessageDialog(null, "Incorrect username or password");
                return false;
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
            return false;
        }
    }
}