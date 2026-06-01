package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Customer {

    private String firstName;
    private String lastName;
    private String companyName;
    private String customerType;
    private String membershipLevel;
    private String phone;
    private String email;
    private String city;
    private String country;

    public Customer() {
    }

    public Customer(String firstName, String lastName, String companyName,
            String customerType, String membershipLevel, String phone,
            String email, String city, String country) {

        this.firstName = firstName;
        this.lastName = lastName;
        this.companyName = companyName;
        this.customerType = customerType;
        this.membershipLevel = membershipLevel;
        this.phone = phone;
        this.email = email;
        this.city = city;
        this.country = country;
    }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }
    public void setMembershipLevel(String membershipLevel) { this.membershipLevel = membershipLevel; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setCity(String city) { this.city = city; }
    public void setCountry(String country) { this.country = country; }

    private String validate() {

        if (firstName == null || firstName.trim().isEmpty())
            return "please enter first name.";

        if (!firstName.matches("[A-Za-z ]+"))
            return "first name must contain letters only.";

        if (lastName == null || lastName.trim().isEmpty())
            return "please enter last name.";

        if (!lastName.matches("[A-Za-z ]+"))
            return "last name must contain letters only.";

        if (phone == null || phone.trim().isEmpty())
            return "please enter phone number.";

        if (!phone.matches("[0-9+]+"))
            return "phone number must contain numbers only.";

        if (email == null || email.trim().isEmpty())
            return "please enter email.";

        if (!email.contains("@") || !email.contains("."))
            return "please enter a valid email address.";

        if (city == null || city.trim().isEmpty())
            return "please enter city.";

        if (!city.matches("[A-Za-z ]+"))
            return "city must contain letters only.";

        if (country == null || country.trim().isEmpty())
            return "please enter country.";

        if (!country.matches("[A-Za-z ]+"))
            return "country must contain letters only.";

        if (customerType == null || customerType.trim().isEmpty())
            return "please select customer type.";

        if (membershipLevel == null || membershipLevel.trim().isEmpty())
            return "please select membership level.";

        return null;
    }
private boolean duplicateCustomer() {
    return DuplicateChecker.exists(
            "select customer_id from customers where email=? or phone=?",
            email,
            phone
    );
}
    public void addCustomer() {
        

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();
            
if (duplicateCustomer()) {
    JOptionPane.showMessageDialog(null, "This customer already exists.");
    return;
}
            String sql = "insert into customers(first_name, last_name, company_name, customer_type, membership_level, phone, email, city, country) values(?,?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());

            if (companyName == null || companyName.trim().isEmpty()) {
                pst.setNull(3, Types.VARCHAR);
            } else {
                pst.setString(3, companyName.trim());
            }

            pst.setString(4, customerType);
            pst.setString(5, membershipLevel);
            pst.setString(6, phone.trim());
            pst.setString(7, email.trim());
            pst.setString(8, city.trim());
            pst.setString(9, country.trim());

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "customer added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "this email or phone already exists.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateCustomer(String oldEmail) {

        String error = validate();
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            String sql = "update customers set first_name=?, last_name=?, company_name=?, customer_type=?, membership_level=?, phone=?, email=?, city=?, country=? where email=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());

            if (companyName == null || companyName.trim().isEmpty()) {
                pst.setNull(3, Types.VARCHAR);
            } else {
                pst.setString(3, companyName.trim());
            }

            pst.setString(4, customerType);
            pst.setString(5, membershipLevel);
            pst.setString(6, phone.trim());
            pst.setString(7, email.trim());
            pst.setString(8, city.trim());
            pst.setString(9, country.trim());
            pst.setString(10, oldEmail);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "customer updated successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null, "this email or phone already exists.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteCustomer() {

        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "no customer selected.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this customer?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from customers where email=?"
            );

            pst.setString(1, email.trim());
            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "customer deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllCustomers(DefaultTableModel model) {

        try {
            Connection con = DBConnection.connect();

            String sql = "select first_name, last_name, phone, email, company_name, customer_type, city, country, membership_level from customers";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("company_name"),
                    rs.getString("customer_type"),
                    rs.getString("city"),
                    rs.getString("country"),
                    rs.getString("membership_level")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading customers: " + e.getMessage());
        }
    }

    public void loadCustomerCards(JLabel total, JLabel business, JLabel personal, JLabel vip) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from customers");
            rs = pst.executeQuery();
            if (rs.next()) total.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from customers where customer_type='business'");
            rs = pst.executeQuery();
            if (rs.next()) business.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from customers where customer_type='personal'");
            rs = pst.executeQuery();
            if (rs.next()) personal.setText(rs.getString(1));

            pst = con.prepareStatement("select count(*) from customers where membership_level='vip'");
            rs = pst.executeQuery();
            if (rs.next()) vip.setText(rs.getString(1));

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading customer cards: " + e.getMessage());
        }
    }
}