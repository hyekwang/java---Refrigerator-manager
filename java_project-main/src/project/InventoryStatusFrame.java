package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.time.LocalDate;

public class InventoryStatusFrame extends JFrame {
	private DefaultTableModel model;
	private JTextField searchNameField;
	private JTextField searchLocationField;
	private JComboBox<String> sortComboBox;

	public InventoryStatusFrame() {
		setIconImage(Toolkit.getDefaultToolkit().getImage("C:\\Users\\dockg\\Downloads\\icon.png"));
		setTitle("재고 조회");
		setIconImage(new ImageIcon("img/icon.png").getImage());
		setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setJMenuBar(MenuUtil.createMenu(this));

		// 테이블 모델 (DBManager 기준 필드)
		model = new DefaultTableModel(new String[] { "ID", "품목명", "중량", "수량", "단가", "보관 위치", "카테고리", "유통기한", "최종 수정일" },
				0);

		JTable table = new JTable(model) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return column == 6; // 6번 카테고리만 수정 가능
			}
		};
		table.setRowHeight(24);
		table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
		table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
		table.getTableHeader().setReorderingAllowed(false);
		table.setGridColor(new Color(220, 220, 220));

		table.setAutoCreateRowSorter(true);

		// ✅ 셀 렌더러 추가 (유통기한 강조)
		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {

				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				// 기본 텍스트 설정
				if (value != null) {
					// 단가 컬럼이면 "원" 붙여서 표시
					if (column == 4) {
						setText(String.format("%,.0f원", Double.parseDouble(value.toString())));
					} else {
						setText(value.toString());
					}
				} else {
					setText("");
				}

				// 유통기한 강조
				int expColIndex = 7;
				Object rawDate = table.getValueAt(row, expColIndex);

				boolean isExpired = false;
				boolean isExpiringSoon = false;

				if (rawDate != null) {
					try {
						LocalDate today = LocalDate.now();
						LocalDate expDate = LocalDate.parse(rawDate.toString());

						if (expDate.isBefore(today)) {
							isExpired = true;
						} else if (!expDate.isAfter(today.plusDays(3))) {
							isExpiringSoon = true;
						}
					} catch (Exception e) {
						// 날짜 파싱 실패 무시
					}
				}

				// 색상 설정
				if (isSelected) {
					c.setBackground(table.getSelectionBackground());
					c.setForeground(table.getSelectionForeground());
				} else if (isExpired) {
					c.setBackground(Color.YELLOW);
					c.setForeground(Color.BLACK);
				} else if (isExpiringSoon) {
					c.setBackground(Color.PINK);
					c.setForeground(Color.BLACK);
				} else {
					if (row % 2 == 0) {
						c.setBackground(new Color(245, 245, 245)); // 교차 배경: 연회색
					} else {
						c.setBackground(Color.WHITE);
					}
					c.setForeground(Color.BLACK);
				}

				return c;
			}
		});

		JScrollPane scrollPane = new JScrollPane(table);

		// 검색 패널
		JPanel searchPanel = new JPanel();
		searchPanel.setBackground(new Color(245, 250, 255)); // 연한 하늘색 배경
		searchPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 149, 237), 2), "검색 조건"),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));
		searchPanel.setBorder(BorderFactory.createTitledBorder("검색 조건"));
		JButton saveBtn = new JButton("변경 저장");
		saveBtn.addActionListener(e -> saveCategoryChanges());
		searchPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

		JLabel label_4 = new JLabel("");
		searchPanel.add(label_4);
		searchPanel.add(saveBtn);

		// ⚠ 선언 후에 add() 진행
		JLabel label_1 = new JLabel("정렬 기준:");
		searchPanel.add(label_1);
		
		Font fieldFont = new Font("맑은 고딕", Font.PLAIN, 13);

		sortComboBox = new JComboBox<>(new String[] {
		    "ID번호순", "입고날짜순", "유통기한순", "가격순", "유통기한 임박", "유통기한 지남"
		});
		sortComboBox.setFont(fieldFont);
		sortComboBox.setPrototypeDisplayValue("유통기한 임박");

		searchPanel.add(label_1);
		searchPanel.add(sortComboBox);

			// 혹시 몰라서 수동 사이즈도 추가
			sortComboBox.setPreferredSize(new Dimension(150, 26));

		JButton sortBtn = new JButton("정렬");

		sortBtn.addActionListener(e -> loadInventory());
		searchPanel.add(sortBtn);

		JLabel label_2 = new JLabel("품목명:");
		searchPanel.add(label_2);

		searchNameField = new JTextField(10);
		searchNameField.setText("");
		searchPanel.add(searchNameField);
		searchNameField.setText("");

		JLabel label_3 = new JLabel("보관 위치:");
		searchPanel.add(label_3);
		searchLocationField = new JTextField(10);
		searchLocationField.setText("");
		searchPanel.add(searchLocationField);
		searchLocationField.setText("");
		JButton searchBtn = new JButton("조회");
		searchBtn.addActionListener(e -> loadInventory());
		searchPanel.add(searchBtn);

		searchBtn.addActionListener(e -> loadInventory());
		JButton resetBtn = new JButton("초기화");
		resetBtn.addActionListener(e -> {
			loadInventory();
		});
		searchPanel.add(resetBtn);
		resetBtn.addActionListener(e -> {
			loadInventory();
		});
		Font labelFont = new Font("맑은 고딕", Font.BOLD, 13);
		Dimension fieldSize = new Dimension(100, 26);

		for (Component comp : searchPanel.getComponents()) {
			if (comp instanceof JLabel label) {
				label.setFont(labelFont);
			} else if (comp instanceof JTextField field) {
				field.setFont(fieldFont);
				field.setPreferredSize(fieldSize);
			} else if (comp instanceof JComboBox combo) {
				combo.setFont(fieldFont);
				combo.setPreferredSize(fieldSize);
			}
		}
		Color primary = new Color(70, 130, 180);
		Color reset = new Color(128, 128, 128);

		for (Component comp : searchPanel.getComponents()) {
			if (comp instanceof JButton btn) {
				btn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
				btn.setFocusPainted(false);
				btn.setForeground(Color.WHITE);

				switch (btn.getText()) {
				case "정렬" -> btn.setBackground(primary);
				case "조회" -> btn.setBackground(primary.darker());
				case "초기화" -> btn.setBackground(reset);
				case "변경 저장" -> btn.setBackground(primary.darker());
				}
			}
		}

		getContentPane().add(searchPanel, BorderLayout.NORTH);
		getContentPane().add(scrollPane, BorderLayout.CENTER);

		loadInventory();
		setVisible(true);
	}

	private void saveCategoryChanges() {
		try {
			Connection conn = DBManager.getConnection();

			for (int i = 0; i < model.getRowCount(); i++) {
				int id = (int) model.getValueAt(i, 0);
				String category = model.getValueAt(i, 6).toString();

				PreparedStatement pstmt = conn.prepareStatement("UPDATE inventory SET category = ? WHERE id = ?");
				pstmt.setString(1, category);
				pstmt.setInt(2, id);
				pstmt.executeUpdate();
			}

			JOptionPane.showMessageDialog(this, "카테고리 변경이 저장되었습니다.");

		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "저장 실패: " + e.getMessage());
		}
	}

	private void loadInventory() {
		model.setRowCount(0);
		try {
			Connection conn = DBManager.getConnection();
			StringBuilder sql = new StringBuilder("SELECT * FROM inventory WHERE 1=1");

			if (!searchNameField.getText().trim().isEmpty()) {
				sql.append(" AND item_name LIKE ?");
			}
			if (!searchLocationField.getText().trim().isEmpty()) {
				sql.append(" AND location LIKE ?");
			}

			String selectedSort = (String) sortComboBox.getSelectedItem();
			LocalDate today = LocalDate.now();
			LocalDate threeDaysLater = today.plusDays(3);

			if ("ID번호순".equals(selectedSort)) {
				sql.append(" ORDER BY id ASC");
			} else if ("입고날짜순".equals(selectedSort)) {
				sql.append(" ORDER BY last_updated DESC");
			} else if ("유통기한순".equals(selectedSort)) {
				sql.append(" ORDER BY expiration_date ASC");
			} else if ("가격순".equals(selectedSort)) {
				sql.append(" ORDER BY price DESC");
			} else if ("유통기한 임박".equals(selectedSort)) {
				sql.append(" AND expiration_date BETWEEN ? AND ? ORDER BY expiration_date ASC");
			} else if ("유통기한 지남".equals(selectedSort)) {
				sql.append(" AND expiration_date < ? ORDER BY expiration_date ASC");
			}

			PreparedStatement pstmt = conn.prepareStatement(sql.toString());
			int index = 1;

			if (!searchNameField.getText().trim().isEmpty()) {
				pstmt.setString(index++, "%" + searchNameField.getText().trim() + "%");
			}
			if (!searchLocationField.getText().trim().isEmpty()) {
				pstmt.setString(index++, "%" + searchLocationField.getText().trim() + "%");
			}

			if ("유통기한 임박".equals(selectedSort)) {
				pstmt.setString(index++, today.toString());
				pstmt.setString(index++, threeDaysLater.toString());
			} else if ("유통기한 지남".equals(selectedSort)) {
				pstmt.setString(index++, today.toString());
			}

			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				model.addRow(new Object[] { rs.getInt("id"), rs.getString("item_name"), rs.getString("weight"),
						rs.getInt("quantity"), rs.getDouble("price"), rs.getString("location"),
						rs.getString("category"), rs.getString("expiration_date"), rs.getString("last_updated") });
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void openAddDialog() {
		JTextField nameField = new JTextField(10);
		JTextField weightField = new JTextField(10);
		JTextField qtyField = new JTextField(10);
		JTextField priceField = new JTextField(10);
		JTextField locationField = new JTextField(10);
		JTextField categoryField = new JTextField(10);
		JTextField expirationField = new JTextField(10); // YYYY-MM-DD

		JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
		panel.add(new JLabel("품목명:"));
		panel.add(nameField);
		panel.add(new JLabel("중량:"));
		panel.add(weightField);
		panel.add(new JLabel("수량:"));
		panel.add(qtyField);
		panel.add(new JLabel("단가:"));
		panel.add(priceField);
		panel.add(new JLabel("보관 위치:"));
		panel.add(locationField);
		panel.add(new JLabel("카테고리:"));
		panel.add(categoryField);
		panel.add(new JLabel("유통기한:"));
		panel.add(expirationField);

		int result = JOptionPane.showConfirmDialog(this, panel, "신규 재고 등록", JOptionPane.OK_CANCEL_OPTION);
		if (result == JOptionPane.OK_OPTION) {
			try {
				String name = nameField.getText().trim();
				String weight = weightField.getText().trim();
				int qty = Integer.parseInt(qtyField.getText().trim());
				double price = Double.parseDouble(priceField.getText().trim());
				String location = locationField.getText().trim();
				String category = categoryField.getText().trim();
				String expiration = expirationField.getText().trim();
				String today = LocalDate.now().toString();

				Connection conn = DBManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(
						"INSERT INTO inventory (item_name, weight, quantity, price, location, category, expiration_date, last_updated) "
								+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
				pstmt.setString(1, name);
				pstmt.setString(2, weight);
				pstmt.setInt(3, qty);
				pstmt.setDouble(4, price);
				pstmt.setString(5, location);
				pstmt.setString(6, category);
				pstmt.setString(7, expiration);
				pstmt.setString(8, today);
				pstmt.executeUpdate();

				JOptionPane.showMessageDialog(this, "재고 등록 완료!");
				loadInventory();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "입력 오류: " + ex.getMessage());
			}
		}
	}
}
