package project;

import javax.swing.*;
import java.awt.*;

public class ConfigFrame extends JFrame {
	private JTextField adminNameField;
    private JTextField adminIdField;
    private JPasswordField passwordField;
    private JComboBox<String> resolutionBox;

    public ConfigFrame() {
    	ConfigManager.loadConfigFromFile();  // ✅ 최신 설정 반영
        setTitle("환경 설정");
        setIconImage(new ImageIcon("img/icon.png").getImage());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setJMenuBar(MenuUtil.createMenu(this));
        setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
        setLocationRelativeTo(null);

        // 구성 요소
        adminNameField = new JTextField(15);
        adminIdField = new JTextField(15);
        passwordField = new JPasswordField(15);

        String[] resolutions = {"1280x720", "1600x900", "1920x1080" };
        resolutionBox = new JComboBox<>(resolutions);
        JButton applyBtn = new JButton("적용");

        // 버튼 이벤트
        applyBtn.addActionListener(e -> applySettings());

        // 레이아웃
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 250, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("마란 고딕", Font.BOLD, 13);
        Font fieldFont = new Font("마란 고딕", Font.PLAIN, 13);
        Dimension fieldSize = new Dimension(180, 28);

        JLabel resLabel = new JLabel("화면 해상도:");
        resLabel.setFont(labelFont);
        resolutionBox.setFont(fieldFont);
        resolutionBox.setPreferredSize(fieldSize);

        JLabel adminLabel = new JLabel("관리자 이름:");
        adminLabel.setFont(labelFont);
        adminNameField.setText(ConfigManager.getAdminName());

        JLabel idLabel = new JLabel("관리자 ID:");
        idLabel.setFont(labelFont);
        adminIdField.setText(ConfigManager.getAdminId());
        adminIdField.setPreferredSize(fieldSize);

        JLabel pwLabel = new JLabel("비밀번호 변경:");
        pwLabel.setFont(labelFont);
        passwordField.setFont(fieldFont);
        passwordField.setPreferredSize(fieldSize);

        applyBtn.setBackground(new Color(70, 130, 180));
        applyBtn.setForeground(Color.WHITE);
        applyBtn.setFont(new Font("마란 고딕", Font.BOLD, 13));
        applyBtn.setFocusPainted(false);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(resLabel, gbc); gbc.gridx = 1;
        panel.add(resolutionBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(adminLabel, gbc); gbc.gridx = 1;
        panel.add(adminNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(idLabel, gbc); gbc.gridx = 1;
        panel.add(adminIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(pwLabel, gbc); gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(applyBtn, gbc);

        add(panel);
        setVisible(true);
    }

    private void applySettings() {
        // 해상도 설정
        String res = (String) resolutionBox.getSelectedItem();
        if (res != null && res.contains("x")) {
            try {
                String[] parts = res.split("x");
                int width = Integer.parseInt(parts[0].trim());
                int height = Integer.parseInt(parts[1].trim());
                ConfigManager.setResolution(width, height);
                setSize(width, height);
                setLocationRelativeTo(null);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "해상도 파싱 오류: " + ex.getMessage());
                return;
            }
        }

        // 관리자 정보 설정
        String adminName = adminNameField.getText().trim();
        String adminId = adminIdField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!adminName.isEmpty()) ConfigManager.setAdminName(adminName);
        if (!adminId.isEmpty()) ConfigManager.setAdminId(adminId);              // ✅ 수정
        if (!password.isEmpty()) ConfigManager.setAdminPassword(password);      // ✅ 수정

        // 설정 저장
        ConfigManager.saveConfigToFile();

        JOptionPane.showMessageDialog(this, "환경설정이 적용 되었습니다.");
    }
}