package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ArrivalLogFrame extends JFrame {
	private DefaultTableModel model;
	private JTextField searchNameField;
	private JTextField searchSupplierField;
	private JComboBox<String> sortComboBox;

	public ArrivalLogFrame() {
		setTitle("입고 내역 조회");
		setIconImage(new ImageIcon("img/icon.png").getImage());
		setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setJMenuBar(MenuUtil.createMenu(this));

		// 테이블 모델
		model = new DefaultTableModel(
				new String[] { "ID", "품목명", "중량", "수량", "단가", "총 가격", "보관 위치", "카테고리", "유통기한", "최종 수정일" }, 0);

		JTable table = new JTable(model);
		table.setAutoCreateRowSorter(true);
		table.setRowHeight(22);
		table.getTableHeader().setReorderingAllowed(false);
		table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
		table.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
		table.setGridColor(new Color(220, 220, 220));
		JScrollPane scrollPane = new JScrollPane(table);

		// 검색 패널
		JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		searchPanel.setBackground(new Color(245, 250, 255));
		searchPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 149, 237), 2), "검색 조건"),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
		searchPanel.setBorder(BorderFactory.createTitledBorder("검색 조건"));
		searchNameField = new JTextField(10);
		searchSupplierField = new JTextField(10);
		sortComboBox = new JComboBox<>(new String[] { "ID번호순", "입고날짜순", "유통기한순", "가격순" });
		sortComboBox.setPreferredSize(new Dimension(160, 26));
		JButton sortBtn = new JButton("정렬");

		sortBtn.addActionListener(e -> loadArrivalLogs());

		searchPanel.add(new JLabel("정렬 기준:"));
		searchPanel.add(sortComboBox);
		searchPanel.add(sortBtn);

		JButton searchBtn = new JButton("조회");
		JButton resetBtn = new JButton("초기화");
		JButton addBtn = new JButton("신규 입고 등록");

		searchPanel.add(new JLabel("품목명:"));
		searchPanel.add(searchNameField);
		searchPanel.add(new JLabel("보관 위치:"));
		searchPanel.add(searchSupplierField);
		searchPanel.add(searchBtn);
		searchPanel.add(resetBtn);
		searchPanel.add(addBtn);

		Color primary = new Color(70, 130, 180); // steel blue
		Color secondary = new Color(128, 128, 128); // gray
		Color action = new Color(60, 160, 100); // green

		for (Component comp : searchPanel.getComponents()) {
			if (comp instanceof JButton btn) {
				btn.setFocusPainted(false);
				btn.setForeground(Color.WHITE);
				btn.setFont(new Font("맑은 고딕", Font.BOLD, 12));

				switch (btn.getText()) {
				case "정렬" -> btn.setBackground(primary);
				case "조회" -> btn.setBackground(primary.darker());
				case "초기화" -> btn.setBackground(secondary);
				case "신규 입고 등록" -> btn.setBackground(action);
				}
			}
		}

		searchBtn.addActionListener(e -> loadArrivalLogs());
		resetBtn.addActionListener(e -> {
			searchNameField.setText("");
			searchSupplierField.setText("");
			loadArrivalLogs();
		});
		addBtn.addActionListener(e -> openAddDialog());

		add(searchPanel, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);

		loadArrivalLogs();
		setVisible(true);
	}

	private void loadArrivalLogs() {
		model.setRowCount(0);
		try {
			Connection conn = DBManager.getConnection();
			StringBuilder sql = new StringBuilder("SELECT * FROM inventory WHERE 1=1");

			if (!searchNameField.getText().trim().isEmpty()) {
				sql.append(" AND item_name LIKE ?");
			}
			if (!searchSupplierField.getText().trim().isEmpty()) {
				sql.append(" AND location LIKE ?");
			}

			String selectedSort = (String) sortComboBox.getSelectedItem();
			if ("ID번호순".equals(selectedSort)) {
				sql.append(" ORDER BY id ASC");
			} else if ("입고날짜순".equals(selectedSort)) {
				sql.append(" ORDER BY last_updated DESC");
			} else if ("유통기한순".equals(selectedSort)) {
				sql.append(" ORDER BY expiration_date ASC");
			} else if ("가격순".equals(selectedSort)) {
				sql.append(" ORDER BY price DESC");
			}

			PreparedStatement pstmt = conn.prepareStatement(sql.toString());

			int index = 1;
			if (!searchNameField.getText().trim().isEmpty()) {
				pstmt.setString(index++, "%" + searchNameField.getText().trim() + "%");
			}
			if (!searchSupplierField.getText().trim().isEmpty()) {
				pstmt.setString(index++, "%" + searchSupplierField.getText().trim() + "%");
			}

			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				int qty = rs.getInt("quantity");
				long price = Math.round(rs.getDouble("price"));
				long totalPrice = price * qty;

				model.addRow(new Object[] { rs.getInt("id"), rs.getString("item_name"), rs.getString("weight"), qty,
						price + "원", totalPrice + "원", rs.getString("location"), rs.getString("category"),
						rs.getString("expiration_date"), rs.getString("last_updated") });
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private String generateUniqueArrivalCode() {
		String code;
		do {
			String prefix = "IN";
			String date = LocalDate.now().toString().replaceAll("-", "");
			int randomNum = (int) (Math.random() * 9000) + 1000;
			code = prefix + date + "-" + randomNum;
		} while (isCodeDuplicate(code));
		return code;
	}

	private boolean isCodeDuplicate(String code) {
		try {
			Connection conn = DBManager.getConnection();
			PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM arrival_log WHERE arrival_code = ?");
			pstmt.setString(1, code);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}

	private void openAddDialog() {
		JTextField nameField = new JTextField(10);
		JTextField weightValueField = new JTextField(5);
		String[] weightUnits = { "kg", "g", "L", "ml" };
		JComboBox<String> weightUnitBox = new JComboBox<>(weightUnits);

		JTextField qtyField = new JTextField(10);
		JTextField totalPriceField = new JTextField(10);
		JTextField supplierField = new JTextField(10);
		JTextField expirationField = new JTextField(10);

		JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
		panel.add(new JLabel("품목명:"));
		panel.add(nameField);
		panel.add(new JLabel("중량:"));
		JPanel weightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		weightPanel.add(weightValueField);
		weightPanel.add(new JLabel(" "));
		weightPanel.add(weightUnitBox);
		panel.add(weightPanel);
		panel.add(new JLabel("수량 (개):"));
		panel.add(qtyField);
		panel.add(new JLabel("총 가격 (원):"));
		panel.add(totalPriceField);
		panel.add(new JLabel("유통기한 (YYYY-MM-DD):"));
		panel.add(expirationField);
		panel.add(new JLabel("보관 위치:"));
		panel.add(supplierField);

		int result = JOptionPane.showConfirmDialog(this, panel, "신규 입고 등록", JOptionPane.OK_CANCEL_OPTION);
		if (result == JOptionPane.OK_OPTION) {
			try {
				String name = nameField.getText().trim();
				String weight = weightValueField.getText().trim() + weightUnitBox.getSelectedItem().toString();
				int qty = Integer.parseInt(qtyField.getText().trim());
				long totalPrice = Long.parseLong(totalPriceField.getText().trim());
				long unitPrice = Math.round((double) totalPrice / qty);
				String expiration = expirationField.getText().trim();
				String location = supplierField.getText().trim();
				String today = LocalDate.now().toString();

				Connection conn = DBManager.getConnection();
				PreparedStatement invStmt = conn.prepareStatement(
						"INSERT INTO inventory (item_name, weight, quantity, price, location, category, expiration_date, last_updated) "
								+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
				invStmt.setString(1, name);
				invStmt.setString(2, weight);
				invStmt.setInt(3, qty);
				invStmt.setDouble(4, unitPrice); // 저장은 숫자로
				invStmt.setString(5, location);
				invStmt.setString(6, "미분류");
				invStmt.setString(7, expiration);
				invStmt.setString(8, today);
				invStmt.executeUpdate();

				JOptionPane.showMessageDialog(this, "입고 등록 완료!");
				loadArrivalLogs();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "입력 오류: " + ex.getMessage());
			}
		}
	}
}
