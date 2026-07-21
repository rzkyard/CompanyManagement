package com.company.view.department;

import com.company.dao.DepartmentDAO;
import com.company.model.Department;
import com.company.util.StyleUtil;
import com.company.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter; // Untuk efek placeholder
import java.awt.event.FocusEvent;   // Untuk efek placeholder

public class DepartmentForm extends JDialog {
    private JTextField nameField;
    private JTextField locationField;
    private JTextField budgetField;

    private Department department;
    private DepartmentTable table; // Digunakan untuk refresh tabel setelah simpan
    private boolean isEditMode;

    // Placeholder texts
    private static final String NAME_PLACEHOLDER = "";
    private static final String LOCATION_PLACEHOLDER = "";
    private static final String BUDGET_PLACEHOLDER = "";

    public DepartmentForm(DepartmentTable table, boolean isEditMode) {
        this.table = table;
        this.isEditMode = isEditMode;

        setTitle(isEditMode ? "Edit Department Details" : "Add New Department");
        setSize(500, 500); // Ukuran sedikit lebih besar
        setModal(true);
        setResizable(false); // Nonaktifkan resize untuk menjaga layout
        setLocationRelativeTo(table); // Tetap di tengah relatif terhadap tabel

        initUI();
    }

    public void setDepartment(Department department) {
        this.department = department;
        if (department != null) {
            // Hapus placeholder sebelum mengisi data aktual
            nameField.setForeground(Color.BLACK);
            locationField.setForeground(Color.BLACK);
            budgetField.setForeground(Color.BLACK);

            nameField.setText(department.getName());
            locationField.setText(department.getLocation());
            budgetField.setText(String.valueOf(department.getBudget()));
        }
    }

    private void initUI() {
        // Main panel with BorderLayout for header, form, and buttons
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        // --- Header Panel ---
        JPanel headerPanel = new JPanel(new GridBagLayout()); // Untuk memusatkan teks
        headerPanel.setBackground(new Color(45, 60, 75)); // Warna latar belakang gelap
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70)); // Tinggi tetap

        JLabel titleLabel = new JLabel(isEditMode ? "Edit Department" : "Add New Department");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Font lebih besar dan bold
        titleLabel.setForeground(Color.WHITE); // Teks putih
        headerPanel.add(titleLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Form Panel (using GridBagLayout for flexible alignment) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 245, 245)); // Latar belakang abu-abu muda
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 15, 40)); // Padding di sekitar form

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0); // Padding antar baris
        gbc.fill = GridBagConstraints.HORIZONTAL; // Komponen mengisi ruang horizontal

        // Name Field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST; // Label rata kiri
        JLabel nameLabel = new JLabel("Department Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameLabel.setForeground(new Color(50, 50, 50));
        formPanel.add(nameLabel, gbc);

        gbc.gridy = 1;
        nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setPreferredSize(new Dimension(280, 35)); // Ukuran yang konsisten
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        addPlaceholder(nameField, NAME_PLACEHOLDER);
        formPanel.add(nameField, gbc);

        // Location Field
        gbc.gridy = 2;
        JLabel locationLabel = new JLabel("Location:");
        locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        locationLabel.setForeground(new Color(50, 50, 50));
        formPanel.add(locationLabel, gbc);

        gbc.gridy = 3;
        locationField = new JTextField();
        locationField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        locationField.setPreferredSize(new Dimension(280, 35));
        locationField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        addPlaceholder(locationField, LOCATION_PLACEHOLDER);
        formPanel.add(locationField, gbc);

        // Budget Field
        gbc.gridy = 4;
        JLabel budgetLabel = new JLabel("Budget (IDR):"); // Menambahkan mata uang
        budgetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        budgetLabel.setForeground(new Color(50, 50, 50));
        formPanel.add(budgetLabel, gbc);

        gbc.gridy = 5;
        budgetField = new JTextField();
        budgetField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        budgetField.setPreferredSize(new Dimension(280, 35));
        budgetField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        addPlaceholder(budgetField, BUDGET_PLACEHOLDER);
        formPanel.add(budgetField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20)); // Padding vertikal lebih besar
        buttonPanel.setBackground(new Color(245, 245, 245)); // Samakan dengan formPanel

        JButton saveButton = new JButton("Save");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setBackground(new Color(0, 123, 255)); // Warna biru cerah
        saveButton.setForeground(Color.WHITE);
        saveButton.setPreferredSize(new Dimension(120, 38));
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        // Hover effect for save button
        saveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(new Color(0, 100, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(new Color(0, 123, 255));
            }
        });
        saveButton.addActionListener(e -> saveDepartment());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelButton.setBackground(new Color(108, 117, 125)); // Warna abu-abu
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(120, 38));
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        // Hover effect for cancel button
        cancelButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(80, 90, 95));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(108, 117, 125));
            }
        });
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    // Utility method to add placeholder text to JTextField
    private void addPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(new Color(150, 150, 150)); // Warna abu-abu untuk placeholder

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK); // Warna teks asli saat diketik
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(150, 150, 150));
                }
            }
        });
    }

    private void saveDepartment() {
        String name = nameField.getText();
        String location = locationField.getText();
        String budgetStr = budgetField.getText();

        // Remove placeholders before validation
        if (name.equals(NAME_PLACEHOLDER)) name = "";
        if (location.equals(LOCATION_PLACEHOLDER)) location = "";
        if (budgetStr.equals(BUDGET_PLACEHOLDER)) budgetStr = "";

        if (ValidationUtil.isNullOrEmpty(name) || ValidationUtil.isNullOrEmpty(location) ||
            ValidationUtil.isNullOrEmpty(budgetStr)) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double budget = Double.parseDouble(budgetStr);

            if (!ValidationUtil.isPositiveNumber(budget)) {
                JOptionPane.showMessageDialog(this, "Budget must be a positive number.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DepartmentDAO dao = new DepartmentDAO();
            boolean success;

            if (isEditMode && department != null) {
                department.setName(name);
                department.setLocation(location);
                department.setBudget(budget);
                success = dao.updateDepartment(department);
            } else {
                // ID 0 for new department (will be generated by DB)
                Department newDept = new Department(0, name, location, budget);
                success = dao.addDepartment(newDept);
            }

            if (success) {
                JOptionPane.showMessageDialog(this,
                        isEditMode ? "Department updated successfully!" : "Department added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                table.refreshTable(); // Refresh the table in the main view
                dispose(); // Close the dialog
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to save department. Please try again.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Budget must be a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}