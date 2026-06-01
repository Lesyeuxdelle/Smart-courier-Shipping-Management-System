package models;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;

public class NavItem {

    private String title;
    private ImageIcon icon;
    private String role;

    public NavItem(String title, ImageIcon icon, String role) {
        this.title = title;
        this.icon = icon;
        this.role = role;
    }

    public void applyToButton(JButton btn) {
        btn.setText("  " + title);
        btn.setIcon(icon);
        btn.setBackground(new Color(9, 14, 30));
        btn.setForeground(new Color(235, 238, 255));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 48));
        btn.setMaximumSize(new Dimension(200, 48));
        btn.setMinimumSize(new Dimension(200, 48));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(18, 28, 55));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(9, 14, 30));
            }
        });
    }

    public void applyLogoutButton(JButton btn) {
        applyToButton(btn);
        btn.setForeground(new Color(255, 100, 100));
        btn.setBackground(new Color(55, 15, 25));
    }

    public static void styleSubButton(JButton btn) {
        btn.setBackground(new Color(13, 20, 40));
        btn.setForeground(new Color(160, 190, 255));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setText("       " + btn.getText());
        btn.setPreferredSize(new Dimension(200, 34));
        btn.setMaximumSize(new Dimension(200, 34));
    }

public static void styleHeader(JPanel header, JTextField search, JLabel profile) {
    header.setBackground(new Color(7, 10, 24));

    search.setBackground(new Color(18, 22, 40));
    search.setForeground(Color.WHITE);
    search.setCaretColor(Color.WHITE);
    search.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(88,101,242),1),
            BorderFactory.createEmptyBorder(5,10,5,10)
        )
    );
    search.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    profile.setForeground(new Color(180, 220, 255));
    profile.setFont(new Font("Segoe UI", Font.BOLD, 13));
    profile.setHorizontalAlignment(SwingConstants.CENTER);
}
  
  public static void collapseButton(JButton btn) {
    btn.setText("");
    btn.setHorizontalAlignment(SwingConstants.CENTER);
}
  
}