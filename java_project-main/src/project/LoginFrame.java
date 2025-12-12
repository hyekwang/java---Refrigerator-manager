package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
	private int failedAttempts = 0;

	public LoginFrame() {
		setIconImage(new ImageIcon("img/icon.png").getImage());
		setTitle("로그인");
		setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// 로그인 배경 설정
		BackgroundPanel backgroundPanel = new BackgroundPanel("img/login_background.png");
		backgroundPanel.setLayout(new GridBagLayout());
		setContentPane(backgroundPanel);

		// 로그인 패널
		JPanel loginPanel = new JPanel(new GridLayout(4, 2, 10, 10));
		loginPanel.setOpaque(false);
		loginPanel.setPreferredSize(new Dimension(300, 150));

		JTextField userField = new JTextField();
		JPasswordField passField = new JPasswordField();
		JButton loginBtn = new JButton("로그인");
		JButton resetBtn = new JButton("비밀번호 재설정");

		JLabel userLabel = new JLabel("아이디");
		userLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
		userLabel.setForeground(Color.WHITE);
		userLabel.setOpaque(true);
		userLabel.setBackground(new Color(0, 0, 0, 100));

		JLabel passLabel = new JLabel("비밀번호");
		passLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
		passLabel.setForeground(Color.WHITE);
		passLabel.setOpaque(true);
		passLabel.setBackground(new Color(0, 0, 0, 100));

		loginPanel.add(userLabel);
		loginPanel.add(userField);
		loginPanel.add(passLabel);
		loginPanel.add(passField);
		loginPanel.add(loginBtn);
		loginPanel.add(resetBtn);

		backgroundPanel.add(loginPanel);

		// 초기값이 없을 경우 디폴트 설정
		// 잘못된 부분을 다음과 같이 수정:
		if ((ConfigManager.getAdminId() == null || ConfigManager.getAdminId().isEmpty())
				&& (ConfigManager.getAdminPassword() == null || ConfigManager.getAdminPassword().isEmpty())) {

			ConfigManager.setAdminId("ChaJunHo0516");
			ConfigManager.setAdminPassword("Junho123");
			ConfigManager.setAdminName("인하공전");
			ConfigManager.saveConfigToFile(); // 저장도 함께!
		}

		// 로그인 액션
		ActionListener loginAction = e -> {
			String username = userField.getText().trim();
			String password = new String(passField.getPassword()).trim();

			String savedId = ConfigManager.getAdminId(); // 아이디 불러오기
			String savedPw = ConfigManager.getAdminPassword(); // 비밀번호 불러오기

			if (username.equals(savedId) && password.equals(savedPw)) {
				// 로그인 성공
				failedAttempts = 0;
				ConfigManager.setAdminName(username); // 이건 이름 표시용으로 OK
				new MainMenu();
				dispose();
			} else {
				failedAttempts++;
				JOptionPane.showMessageDialog(this, "아이디 또는 비밀번호가 올바르지 않습니다.");
				if (failedAttempts >= 3) {
					int option = JOptionPane.showConfirmDialog(this, "비밀번호를 재설정하시겠습니까?", "재설정",
							JOptionPane.YES_NO_OPTION);
					if (option == JOptionPane.YES_OPTION) {
						resetPassword(username);
					}
				}
			}
		};

		loginBtn.addActionListener(loginAction);
		passField.addActionListener(loginAction);
		userField.addActionListener(loginAction);

		resetBtn.addActionListener(e -> {
			String username = userField.getText().trim();
			if (username.isEmpty()) {
				JOptionPane.showMessageDialog(this, "아이디를 입력해주세요.");
			} else {
				resetPassword(username);
			}
		});

		setVisible(true);
	}

	private void resetPassword(String username) {
		if (!username.equals(ConfigManager.getAdminId())) {
			JOptionPane.showMessageDialog(this, "존재하지 않는 아이디입니다.");
			return;
		}

		String newPassword = JOptionPane.showInputDialog(this, "새 비밀번호를 입력하세요:");
		if (newPassword != null && !newPassword.trim().isEmpty()) {
			ConfigManager.setAdminPassword(newPassword.trim());
			ConfigManager.saveConfigToFile();
			JOptionPane.showMessageDialog(this, "비밀번호가 성공적으로 변경되었습니다.");
			failedAttempts = 0;
		} else {
			JOptionPane.showMessageDialog(this, "비밀번호 변경이 취소되었습니다.");
		}
	}

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
		} catch (Exception ignored) {
		}

		ConfigManager.loadConfigFromFile();
		DBManager.initDatabase();
		new LoginFrame();
	}
}