package com.company.view.employee;

import com.company.dao.DepartmentDAO;
import com.company.dao.EmployeeDAO;
import com.company.model.Department;
import com.company.model.Employee;
import com.company.util.StyleUtil;
import com.company.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

public class EmployeeForm extends JDialog {
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField salaryField;
    private JComboBox<Department> departmentCombo;
    private JTextField hireDateField;

    private Employee employee;
    private EmployeeTable table;
    private boolean isEditMode;

    private static final String NAME_PLACEHOLDER = "";
    private static final String EMAIL_PLACEHOLDER = "";
    private static final String PHONE_PLACEHOLDER = "";
    private static final String SALARY_PLACEHOLDER = "";
    private static final String HIREDATE_PLACEHOLDER = "YYYY-MM-DD";

    public EmployeeForm(EmployeeTable table, boolean isEditMode) {
        this.table = table;
        this.isEditMode = isEditMode;

        setTitle(isEditMode ? "Edit Employee Details" : "Add New Employee");
        setSize(500, 700);
        setModal(true);
        setResizable(false);
        setLocationRelativeTo(table);

        initUI();
        loadDepartments(); // Load departments when the form is initialized
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
        if (employee != null) {
            removePlaceholderText(nameField, NAME_PLACEHOLDER);
            removePlaceholderText(emailField, EMAIL_PLACEHOLDER);
            removePlaceholderText(phoneField, PHONE_PLACEHOLDER);
            removePlaceholderText(salaryField, SALARY_PLACEHOLDER);
            removePlaceholderText(hireDateField, HIREDATE_PLACEHOLDER);

            nameField.setText(employee.getName());
            emailField.setText(employee.getEmail());
            phoneField.setText(employee.getPhone());
            salaryField.setText(String.valueOf(employee.getSalary()));

            if (employee.getDepartment() != null) {
                for (int i = 0; i < departmentCombo.getItemCount(); i++) {
                    Department d = departmentCombo.getItemAt(i);
                    if (d != null && d.getId() == employee.getDepartment().getId()) {
                        departmentCombo.setSelectedItem(d);
                        break;
                    }
                }
            } else {
                departmentCombo.setSelectedItem(null); 
            }

            if (employee.getHireDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                hireDateField.setText(sdf.format(employee.getHireDate()));
            } else {
                hireDateField.setText("");
            }
        }
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(45, 60, 75));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        JLabel titleLabel = new JLabel(isEditMode ? "Edit Employee" : "Add New Employee");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        nameField = new JTextField(20);
        addPlaceholderEffect(nameField, NAME_PLACEHOLDER);
        StyleUtil.styleTextField(nameField);
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        emailField = new JTextField(20);
        addPlaceholderEffect(emailField, EMAIL_PLACEHOLDER);
        StyleUtil.styleTextField(emailField);
        formPanel.add(emailField, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        phoneField = new JTextField(20);
        addPlaceholderEffect(phoneField, PHONE_PLACEHOLDER);
        StyleUtil.styleTextField(phoneField);
        formPanel.add(phoneField, gbc);

        // Salary
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Salary:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        salaryField = new JTextField(20);
        addPlaceholderEffect(salaryField, SALARY_PLACEHOLDER);
        StyleUtil.styleTextField(salaryField);
        formPanel.add(salaryField, gbc);

        // Department
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        departmentCombo = new JComboBox<>();
        StyleUtil.styleComboBox(departmentCombo);
        formPanel.add(departmentCombo, gbc);

        // Hire Date
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Hire Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        hireDateField = new JTextField(20);
        addPlaceholderEffect(hireDateField, HIREDATE_PLACEHOLDER);
        StyleUtil.styleTextField(hireDateField);
        formPanel.add(hireDateField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(new Color(240, 242, 245));

        JButton saveButton = new JButton("Save");
        StyleUtil.stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> saveEmployee());
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        StyleUtil.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addPlaceholderEffect(JTextField textField, String placeholder) {
        textField.setText(placeholder);
        textField.setForeground(new Color(150, 150, 150));

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(new Color(150, 150, 150));
                }
            }
        });
    }

    private void removePlaceholderText(JTextField textField, String placeholder) {
        if (textField.getText().equals(placeholder)) {
            textField.setText("");
            textField.setForeground(Color.BLACK);
        }
    }

    private void loadDepartments() {
        DepartmentDAO departmentDAO = new DepartmentDAO();
        List<Department> departments = departmentDAO.getAllDepartments();
        departmentCombo.removeAllItems();
        departmentCombo.addItem(null); // Option for no department
        for (Department dept : departments) {
            departmentCombo.addItem(dept);
        }
    }

    private void saveEmployee() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String salaryText = salaryField.getText().trim();
        Department selectedDepartment = (Department) departmentCombo.getSelectedItem();
        String hireDateText = hireDateField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || salaryText.isEmpty() || hireDateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields must be filled.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid email format.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid phone number format.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Date hireDate;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false); // Make date parsing strict
            hireDate = sdf.parse(hireDateText);
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Hire Date format. Please use YYYY-MM-DD.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double salary = Double.parseDouble(salaryText);
            if (salary < 0) {
                JOptionPane.showMessageDialog(this,
                        "Salary cannot be negative.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            EmployeeDAO dao = new EmployeeDAO();
            boolean success;

            if (isEditMode && employee != null) {
                employee.setName(name);
                employee.setEmail(email);
                employee.setPhone(phone);
                employee.setSalary(salary);
                employee.setDepartment(selectedDepartment);
                employee.setHireDate(hireDate);
                success = dao.updateEmployee(employee);
            } else {
                Employee newEmp = new Employee(0, name, email, phone, salary, selectedDepartment, hireDate);
                success = dao.addEmployee(newEmp);
            }

            if (success) {
                JOptionPane.showMessageDialog(this,
                        isEditMode ? "Employee updated successfully!" : "Employee added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                table.refreshTable();
                dispose();
            } else {
                // Check specific error messages from DAO to give more precise feedback
                String errorMessage = "Failed to save employee. Please check your input and try again.";
                
                // Urutan pengecekan penting untuk pesan error yang lebih relevan
                if (dao.isNameExists(name, isEditMode ? employee.getId() : 0)) {
                    errorMessage = "Failed to save employee: Employee name already exists.";
                } else if (dao.isEmailExists(email, isEditMode ? employee.getId() : 0)) {
                    errorMessage = "Failed to save employee: Email already exists.";
                } else if (dao.isPhoneExists(phone, isEditMode ? employee.getId() : 0)) {
                    errorMessage = "Failed to save employee: Phone number already exists.";
                } else if (dao.isNameEmailPhoneCombinationExists(name, email, phone, isEditMode ? employee.getId() : 0)) {
                    errorMessage = "Failed to save employee: Employee with the same Name, Email, and Phone already exists.";
                }
                JOptionPane.showMessageDialog(this,
                        errorMessage,
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Salary must be a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "An unexpected error occurred: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}