package models;

import DB.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Recipient {

    private int recipientId;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String country;
    private String imagePath;

    public void setRecipientId(int recipientId) {
        this.recipientId = recipientId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    private String validate() {
        if (firstName == null || firstName.trim().isEmpty()) {
            return "please enter first name.";
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            return "please enter last name.";
        }

        if (phone == null || phone.trim().isEmpty()) {
            return "please enter phone.";
        }

        if (email == null || email.trim().isEmpty()) {
            return "please enter email.";
        }

        if (address == null || address.trim().isEmpty()) {
            return "please enter address.";
        }

        if (city == null || city.trim().isEmpty()) {
            return "please enter city.";
        }

        if (country == null || country.trim().isEmpty()) {
            return "please enter country.";
        }

        return null;
    }

    private boolean duplicateRecipient() {
        return DuplicateChecker.exists(
                "select recipient_id from recipients where (email=? or phone=?) and recipient_id<>?",
                email,
                phone,
                recipientId
        );
    }

    public void addRecipient() {

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateRecipient()) {
                JOptionPane.showMessageDialog(null, "This recipient already exists.");
                con.close();
                return;
            }

            String sql = "insert into recipients(first_name, last_name, phone, email, full_address, city, country, image_path) "
                    + "values(?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, phone.trim());
            pst.setString(4, email.trim());
            pst.setString(5, address.trim());
            pst.setString(6, city.trim());
            pst.setString(7, country.trim());
            pst.setString(8, imagePath);

            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "recipient added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateRecipient() {

        if (recipientId == 0) {
            JOptionPane.showMessageDialog(null, "please select a recipient from the table.");
            return;
        }

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            if (duplicateRecipient()) {
                JOptionPane.showMessageDialog(null, "another recipient with the same email or phone already exists.");
                con.close();
                return;
            }

            String sql = "update recipients set first_name=?, last_name=?, phone=?, email=?, full_address=?, city=?, country=?, image_path=? "
                    + "where recipient_id=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, firstName.trim());
            pst.setString(2, lastName.trim());
            pst.setString(3, phone.trim());
            pst.setString(4, email.trim());
            pst.setString(5, address.trim());
            pst.setString(6, city.trim());
            pst.setString(7, country.trim());
            pst.setString(8, imagePath);
            pst.setInt(9, recipientId);

            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "recipient updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteRecipient() {

        if (recipientId == 0) {
            JOptionPane.showMessageDialog(null, "please select a recipient from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this recipient?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from recipients where recipient_id=?"
            );

            pst.setInt(1, recipientId);
            pst.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(null, "recipient deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllRecipients(DefaultTableModel model) {

        try {
            Connection con = DBConnection.connect();

            String sql = "select recipient_id, first_name, last_name, phone, email, full_address, city, country, image_path "
                    + "from recipients";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("recipient_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("full_address"),
                    rs.getString("city"),
                    rs.getString("country"),
                    rs.getString("image_path")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading recipients: " + e.getMessage());
        }
    }

    public void loadRecipientCards(JLabel total, JLabel international) {

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from recipients");
            rs = pst.executeQuery();

            if (rs.next()) {
                total.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from recipients where lower(country) <> 'iraq'");
            rs = pst.executeQuery();

            if (rs.next()) {
                international.setText(rs.getString(1));
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading recipient cards: " + e.getMessage());
        }
    }
}