package project;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class MainMenu extends JFrame {

	public MainMenu() {
		setTitle("창고 재고/매출 관리 시스템");
		setIconImage(new ImageIcon("img/icon.png").getImage());
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
		setLocationRelativeTo(null);
		getContentPane().setLayout(new BorderLayout());

		// 왼쪽 사이드바
		JPanel sidebar = new JPanel();
		sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
		sidebar.setBackground(new Color(45, 55, 72));
		sidebar.setPreferredSize(new Dimension(200, getHeight()));

		sidebar.add(createSidebarButton("img/ArrivalLog.png", "입고", () -> openFrame(new ArrivalLogFrame())));
		sidebar.add(createSidebarButton("img/ShipmentProcess.png", "출고", () -> openFrame(new ShipmentProcessFrame())));
		sidebar.add(createSidebarButton("img/InventoryStatus.png", "재고", () -> openFrame(new InventoryStatusFrame())));
		sidebar.add(createSidebarButton("img/DeliveryStatus.png", "배송", () -> openFrame(new DeliveryStatusFrame())));
		sidebar.add(Box.createVerticalStrut(20));
		sidebar.add(createSidebarButton("img/Setting.png", "환경 설정", () -> openFrame(new ConfigFrame())));

		// 📌 상단 제목
		JLabel title = new JLabel("창고 관리 대시보드", SwingConstants.CENTER);
		title.setFont(new Font("맑은 고딕", Font.BOLD, 28));
		title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

		// 📌 centerPanel 먼저 선언
		JPanel centerPanel = new JPanel(new BorderLayout());

		// ✅ 카드 래퍼 및 카드 구성
		JPanel cardWrapper = new JPanel(new GridBagLayout());
		JPanel cardPanel = new JPanel(new GridLayout(1, 3, 30, 0));
		cardPanel.setPreferredSize(new Dimension(600, 200));

		cardPanel.add(createStatusCard("입고 건수", getArrivalCount()));
		cardPanel.add(createStatusCard("출고 건수", getShipmentCount()));
		cardPanel.add(createStatusCard("유통기한 임박", getExpiringSoon()));

		cardWrapper.add(cardPanel);

		// ✅ centerPanel에 제목 + 카드 추가
		centerPanel.add(title, BorderLayout.NORTH);
		centerPanel.add(cardWrapper, BorderLayout.CENTER);

		// ✅ 프레임에 centerPanel 추가
		getContentPane().add(sidebar, BorderLayout.WEST);
		getContentPane().add(centerPanel, BorderLayout.CENTER);

		setVisible(true);
	}

	private String getArrivalCount() {
		int count = 0;
		try {
			Connection conn = DBManager.getConnection();
			PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM inventory");
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return count + "건";
	}

	private String getShipmentCount() {
		int count = 0;
		try {
			Connection conn = DBManager.getConnection();
			PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM shipment_log");
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return count + "건";
	}

	private String getExpiringSoon() {
		int count = 0;
		try {
			Connection conn = DBManager.getConnection();
			LocalDate today = LocalDate.now();
			LocalDate deadline = today.plusDays(3);
			PreparedStatement pstmt = conn.prepareStatement(
					"SELECT COUNT(*) FROM inventory WHERE expiration_date IS NOT NULL AND expiration_date <= ?");
			pstmt.setDate(1, java.sql.Date.valueOf(deadline));
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				count = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return count + "건";
	}

	private JButton createSidebarButton(String iconPath, String text, Runnable onClick) {
		ImageIcon icon = new ImageIcon(iconPath);
		Image scaled = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
		icon = new ImageIcon(scaled);

		JButton btn = new JButton(text, icon);
		btn.setAlignmentX(Component.CENTER_ALIGNMENT);
		btn.setHorizontalAlignment(SwingConstants.LEFT);
		btn.setIconTextGap(10);
		btn.setMaximumSize(new Dimension(180, 40));
		btn.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
		btn.setFocusPainted(false);
		btn.setBackground(new Color(60, 70, 90));
		btn.setForeground(Color.WHITE);
		btn.setBorderPainted(false);
		btn.addActionListener(e -> onClick.run());
		return btn;
	}

	private JPanel createStatusCard(String title, String value) {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setPreferredSize(new Dimension(180, 180)); // 정사각형 사이즈
		panel.setBackground(Color.WHITE);
		panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

		JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
		titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		titleLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 16));

		JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
		valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		valueLabel.setFont(new Font("맑은 고딕", Font.BOLD, 26));
		valueLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

		panel.add(Box.createVerticalGlue());
		panel.add(titleLabel);
		panel.add(valueLabel);
		panel.add(Box.createVerticalGlue());

		return panel;
	}

	private void openFrame(JFrame frame) {
		frame.setVisible(true);
		this.dispose();
	}

	public static void main(String[] args) {
		DBManager.initDatabase();
		SwingUtilities.invokeLater(MainMenu::new);
	}
}
