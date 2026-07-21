package com.company.view.report;

import com.company.dao.DepartmentDAO;
import com.company.dao.EmployeeDAO;
import com.company.model.Department;
import com.company.model.Employee;
import com.company.util.StyleUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportPanel extends JPanel {

    public ReportPanel() {
        // Menggunakan BorderLayout sebagai layout utama panel
        setLayout(new BorderLayout(0, 20)); // Padding vertikal lebih besar antar bagian
        setBackground(StyleUtil.BACKGROUND_LIGHT); // Latar belakang panel abu-abu terang

        initUI();
    }

    private void initUI() {
        // --- Header Panel ---
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(StyleUtil.DARK_COLOR); // Warna gelap untuk header laporan
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding di sekitar header

        JLabel titleLabel = new JLabel("Pegawai Pintar Reports");
        titleLabel.setFont(StyleUtil.HEADING_FONT.deriveFont(Font.BOLD, 28f)); // Font heading yang lebih besar
        titleLabel.setForeground(StyleUtil.TEXT_LIGHT); // Teks putih
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // --- Content Panel for Tables ---
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 30)); // 2 baris, 1 kolom, padding vertikal
        contentPanel.setBackground(StyleUtil.BACKGROUND_LIGHT);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20)); // Padding horizontal

        // --- Department Summary Table ---
        JPanel deptSummaryPanel = createReportTablePanel("Department Overview", createDepartmentSummaryModel());
        contentPanel.add(deptSummaryPanel);

        // --- Employee Salary Distribution Table ---
        JPanel salaryDistPanel = createReportTablePanel("Employee Salary Distribution", createSalaryDistributionModel());
        contentPanel.add(salaryDistPanel);

        add(contentPanel, BorderLayout.CENTER);
    }

    // Metode bantu untuk membuat panel tabel laporan yang konsisten
    private JPanel createReportTablePanel(String title, DefaultTableModel model) {
        JPanel panel = new JPanel(new BorderLayout(0, 10)); // Padding vertikal antar judul dan tabel
        panel.setBackground(Color.WHITE); // Latar belakang putih untuk setiap kartu laporan
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1), // Border tipis
            BorderFactory.createEmptyBorder(15, 15, 15, 15) // Padding internal
        ));

        // Sub-judul untuk setiap laporan
        JLabel subTitleLabel = new JLabel(title, JLabel.LEFT);
        subTitleLabel.setFont(StyleUtil.SUBHEADING_FONT); // Menggunakan SUBHEADING_FONT
        subTitleLabel.setForeground(StyleUtil.TEXT_DARK);
        panel.add(subTitleLabel, BorderLayout.NORTH);

        JTable reportTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(reportTable);

        // Styling Tabel Laporan
        reportTable.setFont(StyleUtil.BODY_FONT);
        reportTable.setRowHeight(28);
        reportTable.setGridColor(new Color(235, 235, 235));
        reportTable.setSelectionBackground(new Color(220, 230, 240)); // Warna seleksi lembut
        reportTable.setSelectionForeground(StyleUtil.TEXT_DARK);

        JTableHeader header = reportTable.getTableHeader();
        header.setFont(StyleUtil.BOLD_FONT);
        header.setBackground(new Color(80, 90, 100)); // Warna header lebih gelap dari panel
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 32)); // Tinggi header

        // Meratakan kolom numerik ke kanan
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        
        // Atur lebar kolom dan renderer
        if (title.equals("Department Overview")) {
            reportTable.getColumnModel().getColumn(0).setPreferredWidth(200);
            reportTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
            reportTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
            reportTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        } else if (title.equals("Employee Salary Distribution")) {
            reportTable.getColumnModel().getColumn(0).setPreferredWidth(250);
            reportTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        }

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // Metode untuk mengisi data ringkasan departemen
    private DefaultTableModel createDepartmentSummaryModel() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.addColumn("Department");
        model.addColumn("Employees"); // Label lebih singkat
        model.addColumn("Total Salary");
        model.addColumn("Avg. Salary"); // Label lebih singkat

        DepartmentDAO deptDAO = new DepartmentDAO();
        EmployeeDAO empDAO = new EmployeeDAO();
        List<Employee> allEmployees = empDAO.getAllEmployees();

        Map<Integer, List<Employee>> employeesByDepartment = allEmployees.stream()
            .filter(emp -> emp.getDepartment() != null)
            .collect(Collectors.groupingBy(emp -> emp.getDepartment().getId()));

        deptDAO.getAllDepartments().forEach(dept -> {
            List<Employee> deptEmployees = employeesByDepartment.getOrDefault(dept.getId(), List.of());

            long count = deptEmployees.size();
            double totalSalary = deptEmployees.stream().mapToDouble(Employee::getSalary).sum();
            double avgSalary = count > 0 ? totalSalary / count : 0;

            model.addRow(new Object[]{
                dept.getName(),
                count,
                "Rp " + String.format("%,.2f", totalSalary),
                "Rp " + String.format("%,.2f", avgSalary)
            });
        });

        // Menambahkan baris untuk "No Department" (karyawan tanpa departemen)
        long noDeptCount = allEmployees.stream()
            .filter(emp -> emp.getDepartment() == null)
            .count();
        double noDeptTotalSalary = allEmployees.stream()
            .filter(emp -> emp.getDepartment() == null)
            .mapToDouble(Employee::getSalary)
            .sum();
        double noDeptAvgSalary = noDeptCount > 0 ? noDeptTotalSalary / noDeptCount : 0;

        if (noDeptCount > 0) {
            model.addRow(new Object[]{
                "No Department",
                noDeptCount,
                "Rp " + String.format("%,.2f", noDeptTotalSalary),
                "Rp " + String.format("%,.2f", noDeptAvgSalary)
            });
        }


        // Menambahkan baris total (Total Seluruh Karyawan)
        long overallCount = allEmployees.size();
        double overallTotalSalary = allEmployees.stream().mapToDouble(Employee::getSalary).sum();
        double overallAvgSalary = overallCount > 0 ? overallTotalSalary / overallCount : 0;

        // Styling baris total (opsional, bisa pakai renderer kustom jika ingin bold)
        model.addRow(new Object[]{
            "TOTAL",
            overallCount,
            "Rp " + String.format("%,.2f", overallTotalSalary),
            "Rp " + String.format("%,.2f", overallAvgSalary)
        });


        return model;
    }

    // Metode untuk mengisi data distribusi gaji
    private DefaultTableModel createSalaryDistributionModel() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.addColumn("Salary Range");
        model.addColumn("Employee Count");

        EmployeeDAO empDAO = new EmployeeDAO();
        List<Employee> allEmployees = empDAO.getAllEmployees();

        // Menggunakan stream untuk menghitung dalam rentang yang lebih jelas
        long lessThan4M = allEmployees.stream()
                .filter(emp -> emp.getSalary() < 4_000_000)
                .count();

        long between4MAnd7M = allEmployees.stream()
                .filter(emp -> emp.getSalary() >= 4_000_000 && emp.getSalary() < 7_000_000)
                .count();

        long moreThan7M = allEmployees.stream()
                .filter(emp -> emp.getSalary() >= 7_000_000)
                .count();

        long totalEmployees = allEmployees.size();

        model.addRow(new Object[]{"< Rp 4,000,000", lessThan4M});
        model.addRow(new Object[]{"Rp 4,000,000 - Rp 7,000,000", between4MAnd7M});
        model.addRow(new Object[]{">= Rp 7,000,000", moreThan7M});
        
        // Menambahkan total ke tabel distribusi gaji
        model.addRow(new Object[]{"TOTAL", totalEmployees});

        return model;
    }
}