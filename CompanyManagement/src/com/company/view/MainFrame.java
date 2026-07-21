package com.company.view;

import com.company.model.User;
import com.company.util.StyleUtil;
import com.company.view.auth.LoginForm;
import com.company.view.department.DepartmentTable;
import com.company.view.employee.EmployeeTable;
import com.company.view.report.ReportPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.BorderFactory; // Import for borders
import javax.swing.BoxLayout; // Import for vertical layout

public class MainFrame extends JFrame {
    private User currentUser;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JLabel welcomeMessageLabel; // Added for dynamic welcome message

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Company Management"); // Title simpler, welcome message inside
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        // --- Header Panel ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 50, 70)); // Darker header background
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60)); // Fixed height

        welcomeMessageLabel = new JLabel("HALLOO, " + currentUser.getUsername() + "!  ");
        welcomeMessageLabel.setForeground(Color.WHITE);
        welcomeMessageLabel.setFont(StyleUtil.HEADING_FONT.deriveFont(Font.BOLD, 20f)); // Larger, bold font
        welcomeMessageLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); // Padding

        JButton logoutButton = new JButton("Logout");
        StyleUtil.styleSecondaryButton(logoutButton); // Assuming StyleUtil has this
        logoutButton.addActionListener(this::logout);
        logoutButton.setFocusPainted(false); // No focus border

        JPanel headerRightPanel = new JPanel();
        headerRightPanel.setOpaque(false); // Make it transparent to see headerPanel background
        headerRightPanel.add(logoutButton);
        headerRightPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20)); // Padding

        headerPanel.add(welcomeMessageLabel, BorderLayout.WEST);
        headerPanel.add(headerRightPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Sidebar Panel ---
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS)); // Vertical alignment
        sidebarPanel.setBackground(new Color(60, 63, 65)); // Dark background for sidebar
        sidebarPanel.setPreferredSize(new Dimension(200, getHeight())); // Fixed width

        // Add padding at the top of the sidebar
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        // Create buttons for sidebar
        JButton deptButton = createSidebarButton("Departments", "departments");
        JButton empButton = createSidebarButton("Employees", "employees");
        JButton reportButton = createSidebarButton("Reports", "reports");

        sidebarPanel.add(deptButton);
        sidebarPanel.add(empButton);
        sidebarPanel.add(reportButton);

        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        // --- Card Panel for main content ---
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(Color.WHITE); // Clean background for content area

        // Welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel welcomeContentLabel = new JLabel("<html>Pegawai Pintar<h1 style='text-align: center; color: #333;'></h1><p style='text-align: center; color: #555;'></p></html>", JLabel.CENTER);
        welcomeContentLabel.setFont(StyleUtil.HEADING_FONT);
        welcomePanel.add(welcomeContentLabel, BorderLayout.CENTER);
        welcomePanel.setBackground(Color.WHITE); // Ensure welcome panel background is white

        // Add panels to card layout
        cardPanel.add(welcomePanel, "welcome");
        cardPanel.add(new DepartmentTable(), "departments");
        cardPanel.add(new EmployeeTable(), "employees");
        cardPanel.add(new ReportPanel(), "reports");

        // Show welcome panel by default
        cardLayout.show(cardPanel, "welcome");

        mainPanel.add(cardPanel, BorderLayout.CENTER);
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setAlignmentX(CENTER_ALIGNMENT); // Center the button horizontally
        button.setMaximumSize(new Dimension(180, 40)); // Max width for buttons
        button.setPreferredSize(new Dimension(180, 40)); // Preferred size
        button.setMinimumSize(new Dimension(180, 40)); // Minimum size
        button.setBackground(new Color(80, 80, 80)); // Slightly lighter than sidebar
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Modern font
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Padding
        button.setFocusPainted(false); // Remove focus border
        button.setOpaque(true); // Make sure background is visible
        button.setBorderPainted(false); // Remove default button border

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 100, 100)); // Darker on hover
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(80, 80, 80)); // Back to normal
            }
        });

        button.addActionListener(e -> cardLayout.show(cardPanel, cardName));
        return button;
    }

    private void logout(ActionEvent e) {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }

    public static void main(String[] args) {
        // Example User for testing
        User testUser = new User();
        testUser.setUsername("JohnDoe");
        testUser.setRole("Admin");

        SwingUtilities.invokeLater(() -> {
            new MainFrame(testUser).setVisible(true);
        });
    }
}