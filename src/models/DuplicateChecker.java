package models;

import DB.DBConnection;
import java.sql.*;

public class DuplicateChecker {

    public static boolean exists(String sql, Object... values) {

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement(sql);

            for (int i = 0; i < values.length; i++) {
                pst.setObject(i + 1, values[i]);
            }

            ResultSet rs = pst.executeQuery();
            boolean found = rs.next();

            con.close();
            return found;

        } catch (Exception e) {
            System.out.println(e);
            return false;
        }
    }
}