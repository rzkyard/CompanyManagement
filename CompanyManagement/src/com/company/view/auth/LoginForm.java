package com.company.view.auth;

import com.company.dao.UserDAO;
import com.company.model.User;
import com.company.util.StyleUtil; // Pastikan StyleUtil Anda sudah diperbarui atau sesuai
import com.company.view.MainFrame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter; // Untuk efek placeholder
import java.awt.event.FocusEvent;   // Untuk efek placeholder

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    // Placeholder text
    private static final String USERNAME_PLACEHOLDER = "Enter your username";
    private static final String PASSWORD_PLACEHOLDER = "Password";

    public LoginForm() {
        setTitle("Company Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 450); // Ukuran sedikit lebih besar untuk estetika
        setResizable(false); // Tidak bisa diubah ukurannya
        setLocationRelativeTo(null); // Pusat di layar

        initUI();
    }

    private void initUI() {
        // Main panel dengan BorderLayout untuk menampung header dan form
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        // --- Header Panel (atas) ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(45, 60, 75)); // Warna latar belakang gelap untuk header
        headerPanel.setPreferredSize(new Dimension(getWidth(), 80)); // Tinggi tetap
        headerPanel.setLayout(new GridBagLayout()); // Untuk memusatkan teks

        JLabel titleLabel = new JLabel("COMPANY MANAGEMENT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24)); // Font lebih besar, bold
        titleLabel.setForeground(Color.WHITE); // Teks putih
        headerPanel.add(titleLabel); // Tambahkan ke tengah headerPanel

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Content Panel (tengah) ---
        JPanel contentPanel = new JPanel(new GridBagLayout()); // Gunakan GridBagLayout untuk kontrol yang lebih baik
        contentPanel.setBackground(new Color(245, 245, 245)); // Latar belakang abu-abu muda
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40)); // Padding di sekitar form

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); // Padding antar komponen
        gbc.fill = GridBagConstraints.HORIZONTAL; // Komponen mengisi ruang horizontal

        // Label "Login to your account"
        JLabel promptLabel = new JLabel("Login to your account", JLabel.CENTER);
        promptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        promptLabel.setForeground(new Color(80, 80, 80));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Menjangkau dua kolom
        contentPanel.add(promptLabel, gbc);

        // Username Field
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(250, 35)); // Ukuran yang lebih konsisten
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1), // Border abu-abu
            BorderFactory.createEmptyBorder(8, 10, 8, 10) // Padding internal
        ));
        addPlaceholder(usernameField, USERNAME_PLACEHOLDER); // Tambahkan placeholder
        contentPanel.add(usernameField, gbc);

        // Password Field
        gbc.gridy = 2;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(250, 35));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        addPlaceholder(passwordField, PASSWORD_PLACEHOLDER); // Tambahkan placeholder
        contentPanel.add(passwordField, gbc);

        // --- Button Panel (di dalam content panel untuk GridBagLayout) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0)); // Padding antar tombol
        buttonPanel.setOpaque(false); // Transparan agar terlihat latar belakang contentPanel

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(0, 123, 255)); // Warna biru cerah
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(120, 38)); // Ukuran tombol yang lebih besar
        loginButton.setBorderPainted(false); // Hilangkan border default
        loginButton.setFocusPainted(false); // Hilangkan border fokus
        loginButton.addActionListener(e -> login());
        // Hover effect for login button
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 100, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 123, 255));
            }
        });

        JButton cancelButton = new JButton("Exit"); // Ganti "Cancel" jadi "Exit" lebih umum
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelButton.setBackground(new Color(108, 117, 125)); // Warna abu-abu
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(120, 38));
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> System.exit(0));
        // Hover effect for cancel button
        cancelButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(80, 90, 95));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(108, 117, 125));
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 0, 5); // Padding atas lebih besar untuk memisahkan dari field
        contentPanel.add(buttonPanel, gbc);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }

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

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        // Hapus placeholder jika masih ada sebelum validasi
        if (username.equals(USERNAME_PLACEHOLDER)) {
            username = "";
        }
        if (password.equals(PASSWORD_PLACEHOLDER)) { // Ini mungkin tidak relevan untuk JPasswordField
            password = "";
        }

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password are required.",
                    "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.authenticate(username, password);

        if (user != null) {
            dispose(); // Close login window
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(user);
                mainFrame.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                    "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Contoh sederhana untuk menjalankan form login
        // Pastikan UserDAO.authenticate mengembalikan nilai non-null untuk pengujian sukses
        // Atau buat dummy UserDAO dan User untuk pengujian tampilan
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}