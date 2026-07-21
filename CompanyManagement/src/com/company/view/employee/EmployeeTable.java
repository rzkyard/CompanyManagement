package com.company.view.employee;

import com.company.dao.EmployeeDAO;
import com.company.model.Employee;
import com.company.util.StyleUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class EmployeeTable extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private EmployeeDAO employeeDAO;

    // Format tanggal untuk tampilan di tabel
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");

    public EmployeeTable() {
        employeeDAO = new EmployeeDAO();
        // Menggunakan BorderLayout untuk struktur utama panel
        setLayout(new BorderLayout(0, 15)); // Padding vertikal antar bagian
        setBackground(new Color(240, 242, 245)); // Warna latar belakang panel

        // Tambahkan panel pencarian di bagian atas
        // Pembungkus untuk memberikan padding di sekitar searchPanel
        EmployeeSearchPanel searchPanel = new EmployeeSearchPanel(this);
        JPanel searchPanelWrapper = new JPanel(new BorderLayout());
        searchPanelWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 20)); // Padding: Top, Left, Bottom, Right
        searchPanelWrapper.setBackground(new Color(240, 242, 245)); // Samakan warna background wrapper
        searchPanelWrapper.add(searchPanel, BorderLayout.CENTER);
        add(searchPanelWrapper, BorderLayout.NORTH);

        // Inisialisasi tabel
        initTable();

        // Tambahkan tabel ke JScrollPane
        JScrollPane scrollPane = new JScrollPane(table);
        // Border yang lebih modern untuk JScrollPane
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 20, 0, 20), // Padding eksternal
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1) // Border tipis abu-abu
        ));
        // Atur warna background viewport agar konsisten
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Inisialisasi tombol-tombol aksi
        initButtons();
    }

    private void initTable() {
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Kolom tidak dapat diedit langsung di tabel
            }
        };
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Email");
        model.addColumn("Phone");
        model.addColumn("Salary");
        model.addColumn("Department");
        model.addColumn("Hire Date");
        
        table = new JTable(model);
        table.setFillsViewportHeight(true); // Pastikan tabel mengisi seluruh tinggi viewport

        // --- Styling Tabel ---
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Font untuk sel tabel
        table.setRowHeight(30); // Tinggi baris untuk keterbacaan yang lebih baik
        table.setGridColor(new Color(230, 230, 230)); // Warna grid yang lebih lembut
        table.setSelectionBackground(new Color(173, 216, 230)); // Warna seleksi biru muda
        table.setSelectionForeground(Color.BLACK); // Teks hitam saat terpilih

        // Styling Header Tabel
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Font header tebal
        header.setBackground(new Color(60, 63, 65)); // Latar belakang header gelap
        header.setForeground(Color.WHITE); // Teks header putih
        header.setReorderingAllowed(false); // Nonaktifkan reordering kolom
        header.setPreferredSize(new Dimension(header.getWidth(), 35)); // Tinggi header
        header.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50))); // Border header

        // Meratakan teks "Salary" ke kanan
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer); // Kolom "Salary"

        // Meratakan teks "ID" ke tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); // Kolom "ID"
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer); // Kolom "Hire Date" (opsional, bisa juga rata kiri)

        // Mengatur lebar kolom (opsional, sesuaikan kebutuhan)
        table.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
        table.getColumnModel().getColumn(2).setPreferredWidth(200); // Email
        table.getColumnModel().getColumn(3).setPreferredWidth(120); // Phone
        table.getColumnModel().getColumn(4).setPreferredWidth(100); // Salary
        table.getColumnModel().getColumn(5).setPreferredWidth(100); // Department
        table.getColumnModel().getColumn(6).setPreferredWidth(100); // Hire Date

        loadEmployees(); // Muat data awal saat komponen dibuat
    }

    private void initButtons() {
        // Panel tombol aksi
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10)); // Rata kanan, padding antar tombol
        buttonPanel.setBackground(new Color(240, 242, 245)); // Samakan dengan background panel utama

        JButton addButton = new JButton("Add New Employee"); // Label yang lebih deskriptif
        StyleUtil.stylePrimaryButton(addButton);
        addButton.addActionListener(this::addEmployee);

        JButton editButton = new JButton("Edit Selected"); // Label yang lebih deskriptif
        StyleUtil.styleSuccessButton(editButton);
        editButton.addActionListener(this::editEmployee);

        JButton deleteButton = new JButton("Delete Selected"); // Label yang lebih deskriptif
        StyleUtil.styleDangerButton(deleteButton);
        deleteButton.addActionListener(this::deleteEmployee);

        JButton refreshButton = new JButton("Refresh Data"); // Label yang lebih deskriptif
        StyleUtil.styleSecondaryButton(refreshButton);
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // Pembungkus untuk memberikan padding di sekitar buttonPanel
        JPanel buttonPanelWrapper = new JPanel(new BorderLayout());
        buttonPanelWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20)); // Padding: Top, Left, Bottom, Right
        buttonPanelWrapper.setBackground(new Color(240, 242, 245));
        buttonPanelWrapper.add(buttonPanel, BorderLayout.EAST); // Tempatkan di EAST agar FlowLayout.RIGHT bekerja

        add(buttonPanelWrapper, BorderLayout.SOUTH);
    }

    /**
     * Memuat semua data karyawan dari database dan memperbarui tabel.
     */
    public void loadEmployees() {
        model.setRowCount(0); // Kosongkan semua baris yang ada
        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee emp : employees) {
            model.addRow(new Object[]{
                emp.getId(),
                emp.getName(),
                emp.getEmail(),
                emp.getPhone(),
                "Rp " + String.format("%,.2f", emp.getSalary()), // Format gaji
                emp.getDepartment() != null ? emp.getDepartment().getName() : "N/A", // Tampilkan nama departemen atau "N/A"
                emp.getHireDate() != null ? dateFormatter.format(emp.getHireDate()) : "N/A" // Format tanggal
            });
        }
    }

    /**
     * Memperbarui tabel dengan daftar karyawan yang diberikan (misalnya dari hasil pencarian).
     * @param employees Daftar karyawan yang akan ditampilkan.
     */
    public void updateTable(List<Employee> employees) {
        model.setRowCount(0); // Kosongkan semua baris yang ada
        for (Employee emp : employees) {
            model.addRow(new Object[]{
                emp.getId(),
                emp.getName(),
                emp.getEmail(),
                emp.getPhone(),
                "Rp " + String.format("%,.2f", emp.getSalary()), // Format gaji
                emp.getDepartment() != null ? emp.getDepartment().getName() : "N/A", // Tampilkan nama departemen atau "N/A"
                emp.getHireDate() != null ? dateFormatter.format(emp.getHireDate()) : "N/A" // Format tanggal
            });
        }
    }

    private void addEmployee(ActionEvent e) {
        EmployeeForm form = new EmployeeForm(this, false);
        form.setVisible(true);
    }

    private void editEmployee(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an employee from the table to edit.",
                    "No Employee Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Ambil ID dari model (bukan langsung dari table jika ada sorting/filtering)
        int id = (int) model.getValueAt(selectedRow, 0);
        Employee employee = employeeDAO.getEmployeeById(id);
        
        if (employee != null) {
            EmployeeForm form = new EmployeeForm(this, true);
            form.setEmployee(employee);
            form.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selected employee not found in database. Please refresh and try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEmployee(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an employee from the table to delete.",
                    "No Employee Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Ambil ID dan Nama dari model
        int id = (int) model.getValueAt(selectedRow, 0);
        String name = (String) model.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete employee: '" + name + "' (ID: " + id + ")?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = employeeDAO.deleteEmployee(id);
            
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Employee '" + name + "' deleted successfully.",
                        "Deletion Successful", JOptionPane.INFORMATION_MESSAGE);
                refreshTable(); // Muat ulang tabel setelah penghapusan
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete employee '" + name + "'. It might be referenced by other records.",
                        "Deletion Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Memuat ulang data dari database dan memperbarui tabel.
     * Ini dipanggil setelah operasi tambah, edit, atau hapus.
     */
    public void refreshTable() {
        loadEmployees();
    }
}