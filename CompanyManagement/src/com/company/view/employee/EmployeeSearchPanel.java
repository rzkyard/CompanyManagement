
package com.company.view.employee;

import com.company.dao.EmployeeDAO;
import com.company.model.Employee;
import com.company.util.StyleUtil;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EmployeeSearchPanel extends JPanel {
    private EmployeeTable table;
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;

    public EmployeeSearchPanel(EmployeeTable table) {
        this.table = table;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(StyleUtil.PADDING_BORDER);

        // Search components
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        searchTypeCombo = new JComboBox<>(new String[]{"Name", "Email", "Department"});
        StyleUtil.styleComponent(searchTypeCombo);
        
        searchField = new JTextField(20);
        StyleUtil.styleComponent(searchField);
        
        JButton searchButton = new JButton("Search");
        StyleUtil.stylePrimaryButton(searchButton);
        searchButton.addActionListener(e -> searchEmployees());
        
        JButton resetButton = new JButton("Reset");
        StyleUtil.styleSecondaryButton(resetButton);
        resetButton.addActionListener(e -> {
            searchField.setText("");
            table.refreshTable();
        });

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        add(searchPanel, BorderLayout.NORTH);
    }

    private void searchEmployees() {
        String keyword = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();
        
        if (keyword.isEmpty()) {
            table.refreshTable();
            return;
        }

        EmployeeDAO dao = new EmployeeDAO();
        List<Employee> employees = dao.searchEmployees(keyword, searchType);
        table.updateTable(employees);
    }
}