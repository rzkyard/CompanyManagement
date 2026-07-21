package com.company.view.department;

import com.company.dao.DepartmentDAO;
import com.company.model.Department;
import com.company.util.StyleUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class DepartmentTable extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private DepartmentDAO departmentDAO;

    public DepartmentTable() {
        departmentDAO = new DepartmentDAO();
        // Menggunakan BorderLayout untuk struktur utama panel
        setLayout(new BorderLayout(0, 15)); // Padding vertikal antar bagian
        setBackground(new Color(240, 242, 245)); // Warna latar belakang panel

        // Tambahkan panel pencarian di bagian atas
        DepartmentSearchPanel searchPanel = new DepartmentSearchPanel(this);
        // Tambahkan padding di sekitar searchPanel
        JPanel searchPanelWrapper = new JPanel(new BorderLayout());
        searchPanelWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 20)); // Top, Left, Bottom, Right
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
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1) // Border tipis
        ));
        // Atur warna background scrollpane agar konsisten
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
        model.addColumn("Location");
        model.addColumn("Budget");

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

        // Meratakan teks "Budget" ke kanan
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer); // Kolom "Budget"

        // Mengatur lebar kolom (opsional, sesuaikan kebutuhan)
        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // Name
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // Location
        table.getColumnModel().getColumn(3).setPreferredWidth(120); // Budget

        loadDepartments(); // Muat data awal
    }

    private void initButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10)); // Rata kanan, padding antar tombol
        buttonPanel.setBackground(new Color(240, 242, 245)); // Samakan dengan background panel

        JButton addButton = new JButton("Add New"); // Label yang lebih deskriptif
        StyleUtil.stylePrimaryButton(addButton); // Gunakan StyleUtil yang sudah disesuaikan
        addButton.addActionListener(this::addDepartment);

        JButton editButton = new JButton("Edit Selected"); // Label yang lebih deskriptif
        StyleUtil.styleSuccessButton(editButton); // Warna hijau untuk edit (asumsi ada di StyleUtil)
        editButton.addActionListener(this::editDepartment);

        JButton deleteButton = new JButton("Delete Selected"); // Label yang lebih deskriptif
        StyleUtil.styleDangerButton(deleteButton); // Warna merah untuk delete (asumsi ada di StyleUtil)
        deleteButton.addActionListener(this::deleteDepartment);

        JButton refreshButton = new JButton("Refresh Data"); // Label yang lebih deskriptif
        StyleUtil.styleSecondaryButton(refreshButton); // Warna abu-abu untuk refresh
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // Tambahkan padding di sekitar buttonPanel
        JPanel buttonPanelWrapper = new JPanel(new BorderLayout());
        buttonPanelWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20)); // Top, Left, Bottom, Right
        buttonPanelWrapper.setBackground(new Color(240, 242, 245));
        buttonPanelWrapper.add(buttonPanel, BorderLayout.EAST); // Tempatkan di EAST agar FlowLayout.RIGHT bekerja

        add(buttonPanelWrapper, BorderLayout.SOUTH);
    }

    public void loadDepartments() {
        model.setRowCount(0); // Kosongkan semua baris yang ada
        List<Department> departments = departmentDAO.getAllDepartments();

        for (Department dept : departments) {
            model.addRow(new Object[]{
                dept.getId(),
                dept.getName(),
                dept.getLocation(),
                "Rp " + String.format("%,.2f", dept.getBudget()) // Format mata uang
            });
        }
    }

    public void updateTable(List<Department> departments) {
        model.setRowCount(0); // Kosongkan semua baris yang ada
        for (Department dept : departments) {
            model.addRow(new Object[]{
                dept.getId(),
                dept.getName(),
                dept.getName(), // Ubah ini jika ingin menampilkan nama lagi
                dept.getLocation(),
                "Rp " + String.format("%,.2f", dept.getBudget()) // Format mata uang
            });
        }
    }

    private void addDepartment(ActionEvent e) {
        DepartmentForm form = new DepartmentForm(this, false);
        form.setVisible(true);
    }

    private void editDepartment(ActionEvent e) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a department from the table to edit.",
                    "No Department Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Penting: Mengambil ID dari model, bukan langsung dari table (jika ada sorting/filter)
        int id = (int) model.getValueAt(selectedRow, 0);
        Department department = departmentDAO.getDepartmentById(id);

        if (department != null) {
            DepartmentForm form = new DepartmentForm(this, true);
            form.setDepartment(department);
            form.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selected department not found in database. Please refresh and try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDepartment(ActionEvent e) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a department from the table to delete.",
                    "No Department Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ambil ID dan Nama dari model
        int id = (int) model.getValueAt(selectedRow, 0);
        String name = (String) model.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete department: '" + name + "' (ID: " + id + ")?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = departmentDAO.deleteDepartment(id);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Department '" + name + "' deleted successfully.",
                        "Deletion Successful", JOptionPane.INFORMATION_MESSAGE);
                refreshTable(); // Muat ulang tabel setelah penghapusan
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete department '" + name + "'. It might be referenced by other records.",
                        "Deletion Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Memuat ulang data dari database dan memperbarui tabel.
     * Ini dipanggil setelah operasi tambah, edit, atau hapus.
     */
    public void refreshTable() {
        loadDepartments();
    }
}