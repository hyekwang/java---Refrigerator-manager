package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DeliveryStatusFrame extends JFrame {
	private DefaultTableModel model;

	public DeliveryStatusFrame() {
		setIconImage(Toolkit.getDefaultToolkit().getImage("C:\\Users\\dockg\\Downloads\\icon.png"));
		setTitle("배송 상태 관리");
		setIconImage(new ImageIcon("img/icon.png").getImage());
		setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight()); // ✅ 해상도 반영
		setLocationRelativeTo(null); // ✅ 중앙 정렬
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		setJMenuBar(MenuUtil.createMenu(this));

		model = new DefaultTableModel(new String[] { "ID", "출고번호", "수량", "출발일", "예상 도착일", "배송 상태", "배송업체" }, 0);

		JTable table = new JTable(model);
		table.setAutoCreateRowSorter(true);
		table.setRowHeight(24);
		table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
		table.setGridColor(new Color(220, 220, 220));
		table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
		table.getTableHeader().setReorderingAllowed(false);
		JScrollPane scrollPane = new JScrollPane(table);

		JButton updateStatusBtn = new JButton("배송 상태 수정");
		JButton backBtn = new JButton("메인 메뉴로");
		// 버튼 스타일 설정
		Color primary = new Color(70, 130, 180);
		Color secondary = new Color(100, 100, 100);

		updateStatusBtn.setBackground(primary);
		updateStatusBtn.setForeground(Color.WHITE);
		updateStatusBtn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
		updateStatusBtn.setFocusPainted(false);

		backBtn.setBackground(secondary);
		backBtn.setForeground(Color.WHITE);
		backBtn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
		backBtn.setFocusPainted(false);
		backBtn.addActionListener(e -> {
			dispose(); // 현재 창 닫기
			new MainMenu(); // 메인 메뉴 새로 열기
		});

		updateStatusBtn.addActionListener(e -> {
			int selected = table.getSelectedRow();
			if (selected >= 0) {
				String[] statuses = { "배송 중", "배송 완료" };
				String newStatus = (String) JOptionPane.showInputDialog(this, "배송 상태 선택:", "배송 상태 변경",
						JOptionPane.PLAIN_MESSAGE, null, statuses, statuses[0]);
				if (newStatus != null) {
					int id = (int) model.getValueAt(selected, 0);
					updateStatus(id, newStatus);
					loadDeliveryData();
				}
			} else {
				JOptionPane.showMessageDialog(this, "수정할 항목을 선택하세요.");
			}
		});

		getContentPane().add(scrollPane, BorderLayout.CENTER);
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttonPanel.setBackground(new Color(245, 250, 255)); // 연한 배경
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		buttonPanel.add(backBtn);
		buttonPanel.add(updateStatusBtn);
		getContentPane().add(buttonPanel, BorderLayout.SOUTH);

		loadDeliveryData();
		setVisible(true);
	}

	private void loadDeliveryData() {
		model.setRowCount(0);
		try {
			Connection conn = DBManager.getConnection();
			String sql = "SELECT * FROM delivery_status";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				model.addRow(new Object[] { rs.getInt("id"), rs.getInt("shipment_id"), rs.getInt("quantity"),
						rs.getString("start_date"), rs.getString("expected_arrival"), rs.getString("status"),
						rs.getString("destination") });
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void updateStatus(int id, String newStatus) {
		try {
			Connection conn = DBManager.getConnection();
			String sql = "UPDATE delivery_status SET status = ? WHERE id = ?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, newStatus);
			pstmt.setInt(2, id);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
