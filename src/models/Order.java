package models;

import DB.DBConnection;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Order {

    private int orderId;
    private String customerName;
    private String recipientName;
    private String storeName;
    private Date orderDate;
    private double weight;
    private double totalCost;
    private String currency;
    private String status;
    private double discount;

    public void setOrderId(int orderId) { this.orderId = orderId; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setStatus(String status) { this.status = status; }
    public void setDiscount(double discount) { this.discount = discount; }
    

    private int findCustomerId(Connection con) throws Exception {
        String sql = "select customer_id from customers where lower(concat(first_name, ' ', last_name)) = lower(?)";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, customerName.trim());
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt("customer_id");
        }

        return 0;
    }

    private int findRecipientId(Connection con) throws Exception {
        String sql = "select recipient_id from recipients where lower(concat(first_name, ' ', last_name)) = lower(?)";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, recipientName.trim());
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt("recipient_id");
        }

        return 0;
    }

    private int findStoreId(Connection con) throws Exception {
        String sql = "select store_id from stores where lower(store_name) = lower(?)";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, storeName.trim());
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt("store_id");
        }

        return 0;
    }

    private String validate() {

        if (customerName == null || customerName.trim().isEmpty()) {
            return "please enter customer full name.";
        }

        if (recipientName == null || recipientName.trim().isEmpty()) {
            return "please enter recipient full name.";
        }

        if (storeName == null || storeName.trim().isEmpty()) {
            return "please enter store name.";
        }

        if (orderDate == null) {
            return "please choose order date.";
        }

        if (weight <= 0) {
            return "weight must be more than zero.";
        }

        if (totalCost <= 0) {
            return "total cost must be more than zero.";
        }

        if (discount < 0) {
            return "discount cannot be negative.";
        }

        if (currency == null || currency.trim().isEmpty()) {
            return "please select currency.";
        }

        if (status == null || status.trim().isEmpty()) {
            return "please select status.";
        }

        return null;
    }

    private boolean duplicateOrderExists(Connection con, int customerId, int recipientId, int storeId) throws Exception {

        String sql = "select order_id from orders "
                + "where customer_id=? and recipient_id=? and store_id=? "
                + "and order_date=? and total_weight=? and total_cost=? "
                + "and cost_currency=? and order_status=? and discount=?";

        PreparedStatement pst = con.prepareStatement(sql);

        pst.setInt(1, customerId);
        pst.setInt(2, recipientId);
        pst.setInt(3, storeId);
        pst.setDate(4, new java.sql.Date(orderDate.getTime()));
        pst.setDouble(5, weight);
        pst.setDouble(6, totalCost);
        pst.setString(7, currency);
        pst.setString(8, status);
        pst.setDouble(9, discount);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            int foundId = rs.getInt("order_id");

            if (orderId == 0 || foundId != orderId) {
                return true;
            }
        }

        return false;
    }
    private boolean duplicateOrder(int customerId, int recipientId, int storeId) {
    return DuplicateChecker.exists(
            "select order_id from orders where customer_id=? and recipient_id=? and store_id=? and order_date=? and total_weight=? and total_cost=?",
            customerId,
            recipientId,
            storeId,
            new java.sql.Date(orderDate.getTime()),
            weight,
            totalCost
    );
}

    public void addOrder() {

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            int customerId = findCustomerId(con);
            int recipientId = findRecipientId(con);
            int storeId = findStoreId(con);
            
            if (duplicateOrder(customerId, recipientId, storeId)) {
    JOptionPane.showMessageDialog(null, "This order already exists.");
    return;
}

            if (customerId == 0) {
                JOptionPane.showMessageDialog(null, "customer not found. please type full name exactly.");
                con.close();
                return;
            }

            if (recipientId == 0) {
                JOptionPane.showMessageDialog(null, "recipient not found. please type full name exactly.");
                con.close();
                return;
            }

            if (storeId == 0) {
                JOptionPane.showMessageDialog(null, "store not found. please type store name exactly.");
                con.close();
                return;
            }

            if (duplicateOrderExists(con, customerId, recipientId, storeId)) {
                JOptionPane.showMessageDialog(null, "this order already exists.");
                con.close();
                return;
            }

            String sql = "insert into orders(customer_id, recipient_id, store_id, order_date, total_weight, total_cost, cost_currency, order_status, discount) values(?,?,?,?,?,?,?,?,?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, customerId);
            pst.setInt(2, recipientId);
            pst.setInt(3, storeId);
            pst.setDate(4, new java.sql.Date(orderDate.getTime()));
            pst.setDouble(5, weight);
            pst.setDouble(6, totalCost);
            pst.setString(7, currency);
            pst.setString(8, status);
            pst.setDouble(9, discount);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "order added successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void updateOrder() {

        if (orderId == 0) {
            JOptionPane.showMessageDialog(null, "please select an order from the table.");
            return;
        }

        String error = validate();

        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return;
        }

        try {
            Connection con = DBConnection.connect();

            int customerId = findCustomerId(con);
            int recipientId = findRecipientId(con);
            int storeId = findStoreId(con);

            if (customerId == 0) {
                JOptionPane.showMessageDialog(null, "customer not found. please type full name exactly.");
                con.close();
                return;
            }

            if (recipientId == 0) {
                JOptionPane.showMessageDialog(null, "recipient not found. please type full name exactly.");
                con.close();
                return;
            }

            if (storeId == 0) {
                JOptionPane.showMessageDialog(null, "store not found. please type store name exactly.");
                con.close();
                return;
            }

            if (duplicateOrderExists(con, customerId, recipientId, storeId)) {
                JOptionPane.showMessageDialog(null, "another order with the same information already exists.");
                con.close();
                return;
            }

            String sql = "update orders set customer_id=?, recipient_id=?, store_id=?, order_date=?, total_weight=?, total_cost=?, cost_currency=?, order_status=?, discount=? where order_id=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, customerId);
            pst.setInt(2, recipientId);
            pst.setInt(3, storeId);
            pst.setDate(4, new java.sql.Date(orderDate.getTime()));
            pst.setDouble(5, weight);
            pst.setDouble(6, totalCost);
            pst.setString(7, currency);
            pst.setString(8, status);
            pst.setDouble(9, discount);
            pst.setInt(10, orderId);

            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "order updated successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void deleteOrder() {

        if (orderId == 0) {
            JOptionPane.showMessageDialog(null, "please select an order from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "are you sure you want to delete this order?",
                "confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.connect();

            PreparedStatement pst = con.prepareStatement(
                    "delete from orders where order_id=?"
            );

            pst.setInt(1, orderId);
            pst.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(null, "order deleted successfully.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error: " + e.getMessage());
        }
    }

    public void getAllOrders(DefaultTableModel model) {

        try {
            Connection con = DBConnection.connect();

            String sql = "select o.order_id, "
                    + "concat(c.first_name, ' ', c.last_name) as customer_name, "
                    + "concat(r.first_name, ' ', r.last_name) as recipient_name, "
                    + "s.store_name, o.order_date, o.total_weight, o.total_cost, "
                    + "o.cost_currency, o.order_status, o.discount "
                    + "from orders o "
                    + "join customers c on o.customer_id = c.customer_id "
                    + "join recipients r on o.recipient_id = r.recipient_id "
                    + "join stores s on o.store_id = s.store_id";

            ResultSet rs = con.createStatement().executeQuery(sql);

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("order_id"),
                    rs.getString("customer_name"),
                    rs.getString("recipient_name"),
                    rs.getString("store_name"),
                    rs.getDate("order_date"),
                    rs.getDouble("total_weight"),
                    rs.getDouble("total_cost"),
                    rs.getString("cost_currency"),
                    rs.getString("order_status"),
                    rs.getDouble("discount")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading orders: " + e.getMessage());
        }
    }

    public void loadOrderCards(JLabel total, JLabel processing, JLabel delivered, JLabel revenue) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst;
            ResultSet rs;

            pst = con.prepareStatement("select count(*) from orders");
            rs = pst.executeQuery();
            if (rs.next()) {
                total.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from orders where order_status='processing'");
            rs = pst.executeQuery();
            if (rs.next()) {
                processing.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select count(*) from orders where order_status='delivered'");
            rs = pst.executeQuery();
            if (rs.next()) {
                delivered.setText(rs.getString(1));
            }

            pst = con.prepareStatement("select ifnull(sum(total_cost),0) from orders");
            rs = pst.executeQuery();
            if (rs.next()) {
                revenue.setText(rs.getString(1));
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error loading order cards: " + e.getMessage());
        }
    }
    
     
    public void generateReceipt(int orderId) {

    if (orderId == 0) {
        JOptionPane.showMessageDialog(null, "Please select an order first.");
        return;
    }

    try {
        Connection con = DBConnection.connect();

        String sql = "select o.order_id, "
                + "concat(c.first_name, ' ', c.last_name) as customer_name, "
                + "concat(r.first_name, ' ', r.last_name) as recipient_name, "
                + "s.store_name, o.order_date, o.total_weight, o.total_cost, "
                + "o.cost_currency, o.order_status "
                + "from orders o "
                + "join customers c on o.customer_id = c.customer_id "
                + "join recipients r on o.recipient_id = r.recipient_id "
                + "join stores s on o.store_id = s.store_id "
                + "where o.order_id=?";

        PreparedStatement pst = con.prepareStatement(sql);
        pst.setInt(1, orderId);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            java.io.File folder = new java.io.File("receipts");

            if (!folder.exists()) {
                folder.mkdir();
            }

            String fileName = "receipts/order_receipt_" + orderId + ".txt";

            java.io.FileWriter fw = new java.io.FileWriter(fileName);

            fw.write("SHIPCO MANAGEMENT RECEIPT\n");
            fw.write("===========================\n\n");

            fw.write("Order ID: " + rs.getInt("order_id") + "\n");
            fw.write("Customer: " + rs.getString("customer_name") + "\n");
            fw.write("Recipient: " + rs.getString("recipient_name") + "\n");
            fw.write("Store: " + rs.getString("store_name") + "\n");
            fw.write("Order Date: " + rs.getDate("order_date") + "\n");
            fw.write("Total Weight: " + rs.getDouble("total_weight") + " kg\n");
            fw.write("Total Cost: " + rs.getDouble("total_cost") + " " + rs.getString("cost_currency") + "\n");
            fw.write("Order Status: " + rs.getString("order_status") + "\n\n");

            fw.write("Thank you for using ShipCo Management.\n");

            fw.close();

            JOptionPane.showMessageDialog(null, "Receipt created successfully:\n" + fileName);
        } else {
            JOptionPane.showMessageDialog(null, "Order not found.");
        }

        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Receipt error: " + e.getMessage());
    }
}
}