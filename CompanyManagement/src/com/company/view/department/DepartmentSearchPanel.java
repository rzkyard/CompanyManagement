package com.company.view.department;

import com.company.dao.DepartmentDAO;
import com.company.model.Department;
import com.company.util.StyleUtil; // Pastikan StyleUtil Anda konsisten
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter; // Untuk efek placeholder
import java.awt.event.FocusEvent;   // Untuk efek placeholder
import java.util.List;

public class DepartmentSearchPanel extends JPanel {
    private DepartmentTable table;
    private JTextField searchField;

    // Placeholder text untuk input pencarian
    private static final String SEARCH_PLACEHOLDER = "Search by department name or location...";

    public DepartmentSearchPanel(DepartmentTable table) {
        this.table = table;
        initUI();
    }

    private void initUI() {
        // Menggunakan GridBagLayout untuk kontrol tata letak yang lebih baik
        setLayout(new GridBagLayout());
        // Latar belakang panel pencarian sedikit berbeda agar menonjol
        setBackground(new Color(235, 235, 235)); // Warna abu-abu yang lebih terang
        // Padding di sekitar panel untuk memberikan ruang
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding antar komponen
        gbc.anchor = GridBagConstraints.WEST; // Komponen rata kiri secara default

        // Label 'Search Department:'
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel searchLabel = new JLabel("Search Department:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Font lebih menonjol
        searchLabel.setForeground(new Color(50, 50, 50)); // Warna teks gelap
        add(searchLabel, gbc);

        // Input Field Pencarian
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL; // TextField mengisi ruang horizontal
        gbc.weightx = 1.0; // TextField akan mengambil semua ruang horizontal yang tersisa
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(300, 35)); // Ukuran yang konsisten
        // Border yang halus dan padding internal
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1), // Border abu-abu tipis
            BorderFactory.createEmptyBorder(8, 10, 8, 10) // Padding internal
        ));
        addPlaceholder(searchField, SEARCH_PLACEHOLDER); // Tambahkan placeholder
        add(searchField, gbc);

        // Tombol 'Search'
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0; // Tombol tidak akan meluas
        gbc.fill = GridBagConstraints.NONE; // Tidak mengisi ruang
        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchButton.setBackground(new Color(0, 123, 255)); // Warna biru primer
        searchButton.setForeground(Color.WHITE); // Teks putih
        searchButton.setPreferredSize(new Dimension(100, 35)); // Ukuran tombol konsisten
        searchButton.setBorderPainted(false); // Hilangkan border default
        searchButton.setFocusPainted(false); // Hilangkan fokus border
        addHoverEffect(searchButton, new Color(0, 123, 255), new Color(0, 100, 200)); // Efek hover
        searchButton.addActionListener(e -> searchDepartments());
        add(searchButton, gbc);

        // Tombol 'Reset'
        gbc.gridx = 3;
        gbc.gridy = 0;
        JButton resetButton = new JButton("Reset");
        resetButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resetButton.setBackground(new Color(108, 117, 125)); // Warna abu-abu sekunder
        resetButton.setForeground(Color.WHITE); // Teks putih
        resetButton.setPreferredSize(new Dimension(100, 35)); // Ukuran tombol konsisten
        resetButton.setBorderPainted(false);
        resetButton.setFocusPainted(false);
        addHoverEffect(resetButton, new Color(108, 117, 125), new Color(80, 90, 95)); // Efek hover
        resetButton.addActionListener(e -> {
            searchField.setText(SEARCH_PLACEHOLDER); // Reset teks ke placeholder
            searchField.setForeground(new Color(150, 150, 150)); // Reset warna placeholder
            table.refreshTable(); // Muat ulang semua data tabel
        });
        add(resetButton, gbc);
    }

    /**
     * Menambahkan fungsionalitas placeholder ke JTextField.
     * Teks placeholder muncul saat field kosong dan tidak fokus,
     * dan hilang saat fokus atau diisi.
     * @param field JTextField yang akan diberi placeholder
     * @param placeholder Teks placeholder yang akan ditampilkan
     */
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

    /**
     * Menambahkan efek hover pada JButton.
     * @param button JButton yang akan diberi efek hover
     * @param normalColor Warna latar belakang normal tombol
     * @param hoverColor Warna latar belakang tombol saat di-hover
     */
    private void addHoverEffect(JButton button, Color normalColor, Color hoverColor) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(normalColor);
            }
        });
    }

    private void searchDepartments() {
        String keyword = searchField.getText().trim();

        // Jika teks pencarian adalah placeholder atau kosong, kembalikan semua data
        if (keyword.equals(SEARCH_PLACEHOLDER) || keyword.isEmpty()) {
            table.refreshTable();
            return;
        }

        DepartmentDAO dao = new DepartmentDAO();
        List<Department> departments = dao.searchDepartments(keyword);
        table.updateTable(departments);
    }
}