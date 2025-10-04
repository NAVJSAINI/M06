import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StaffManagement extends JFrame {
    // Adjust these if your MySQL user/password differ
    private static final String DB_URL = "jdbc:mysql://localhost:3306/staffdb?serverTimezone=UTC&useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // XAMPP default often has empty password

    private JTextField idField = new JTextField(12);
    private JTextField lastNameField = new JTextField(15);
    private JTextField firstNameField = new JTextField(15);
    private JTextField miField = new JTextField(2);
    private JTextField addressField = new JTextField(20);
    private JTextField cityField = new JTextField(15);
    private JTextField stateField = new JTextField(3);
    private JTextField telephoneField = new JTextField(12);
    private JTextField emailField = new JTextField(25);

    public StaffManagement() {
        super("Staff Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridLayout(9, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("ID (char(9))"));
        form.add(idField);
        form.add(new JLabel("Last Name"));
        form.add(lastNameField);
        form.add(new JLabel("First Name"));
        form.add(firstNameField);
        form.add(new JLabel("MI"));
        form.add(miField);
        form.add(new JLabel("Address"));
        form.add(addressField);
        form.add(new JLabel("City"));
        form.add(cityField);
        form.add(new JLabel("State"));
        form.add(stateField);
        form.add(new JLabel("Telephone"));
        form.add(telephoneField);
        form.add(new JLabel("Email"));
        form.add(emailField);

        JButton viewBtn = new JButton("View");
        JButton insertBtn = new JButton("Insert");
        JButton updateBtn = new JButton("Update");

        viewBtn.addActionListener(e -> viewRecord());
        insertBtn.addActionListener(e -> insertRecord());
        updateBtn.addActionListener(e -> updateRecord());

        JPanel buttons = new JPanel();
        buttons.add(viewBtn);
        buttons.add(insertBtn);
        buttons.add(updateBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void viewRecord() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an ID to view.");
            return;
        }
        String sql = "SELECT * FROM Staff WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lastNameField.setText(rs.getString("lastName"));
                    firstNameField.setText(rs.getString("firstName"));
                    miField.setText(rs.getString("mi"));
                    addressField.setText(rs.getString("address"));
                    cityField.setText(rs.getString("city"));
                    stateField.setText(rs.getString("state"));
                    telephoneField.setText(rs.getString("telephone"));
                    emailField.setText(rs.getString("email"));
                    JOptionPane.showMessageDialog(this, "Record loaded.");
                } else {
                    JOptionPane.showMessageDialog(this, "No record for ID: " + id);
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void insertRecord() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID is required to insert.");
            return;
        }
        String sql = "INSERT INTO Staff (id,lastName,firstName,mi,address,city,state,telephone,email) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, lastNameField.getText().trim());
            ps.setString(3, firstNameField.getText().trim());
            ps.setString(4, miField.getText().trim());
            ps.setString(5, addressField.getText().trim());
            ps.setString(6, cityField.getText().trim());
            ps.setString(7, stateField.getText().trim());
            ps.setString(8, telephoneField.getText().trim());
            ps.setString(9, emailField.getText().trim());
            int rows = ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Inserted " + rows + " row(s).");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void updateRecord() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID is required to update.");
            return;
        }
        String sql = "UPDATE Staff SET lastName=?, firstName=?, mi=?, address=?, city=?, state=?, telephone=?, email=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lastNameField.getText().trim());
            ps.setString(2, firstNameField.getText().trim());
            ps.setString(3, miField.getText().trim());
            ps.setString(4, addressField.getText().trim());
            ps.setString(5, cityField.getText().trim());
            ps.setString(6, stateField.getText().trim());
            ps.setString(7, telephoneField.getText().trim());
            ps.setString(8, emailField.getText().trim());
            ps.setString(9, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Updated " + rows + " row(s).");
            } else {
                JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StaffManagement app = new StaffManagement();
            app.pack();
            app.setLocationRelativeTo(null);
            app.setVisible(true);
        });
    }
}
