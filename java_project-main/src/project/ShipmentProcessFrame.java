// ✅  출고 완료 데이터 확인 및 수정 + 출고 처리 기능 포함 프레임
package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ShipmentProcessFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchNameField;
    private JTextField searchDestinationField;
    private JComboBox<String> statusFilterBox;
    private boolean viewShipmentLogOnly = false;

    public ShipmentProcessFrame() {
        setTitle("출고 관리");
        setSize(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setIconImage(Toolkit.getDefaultToolkit().getImage("img/icon.png"));
        setJMenuBar(MenuUtil.createMenu(this));

        table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(245, 250, 255));
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 149, 237), 2), "검색 조건"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        searchNameField = new JTextField(10);
        searchDestinationField = new JTextField(10);
        statusFilterBox = new JComboBox<>(new String[] { "전체", "승인대기중", "승인완료" });
        statusFilterBox.setEnabled(false);

        JButton searchBtn = new JButton("조회");
        JButton resetBtn = new JButton("초기화");
        JButton updateBtn = new JButton("변경 저장");
        JButton shipBtn = new JButton("출고 처리");
        JButton viewLogBtn = new JButton("출고 완료 확인");

        searchBtn.addActionListener(e -> loadShipmentLogs());
        resetBtn.addActionListener(e -> {
            searchNameField.setText("");
            searchDestinationField.setText("");
            statusFilterBox.setSelectedIndex(0);
            statusFilterBox.setEnabled(false);
            viewShipmentLogOnly = false;
            loadShipmentLogs();
        });
        updateBtn.addActionListener(e -> saveChanges());
        shipBtn.addActionListener(e -> handleShipment());
        viewLogBtn.addActionListener(e -> {
            viewShipmentLogOnly = true;
            statusFilterBox.setEnabled(true);
            loadShipmentLogs();
        });

        searchPanel.add(new JLabel("품목명:"));
        searchPanel.add(searchNameField);
        searchPanel.add(new JLabel("보관장소:"));
        searchPanel.add(searchDestinationField);
        searchPanel.add(new JLabel("승인 상태:"));
        searchPanel.add(statusFilterBox);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        searchPanel.add(updateBtn);
        searchPanel.add(shipBtn);
        searchPanel.add(viewLogBtn);

        Font labelFont = new Font("맑은 고딕", Font.BOLD, 13);
        Font fieldFont = new Font("맑은 고딕", Font.PLAIN, 13);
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
        Color warning = new Color(255, 140, 0);
        Color danger = new Color(180, 50, 50);
        Color neutral = new Color(100, 100, 100);

        for (Component comp : searchPanel.getComponents()) {
            if (comp instanceof JButton btn) {
                btn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
                btn.setFocusPainted(false);
                btn.setForeground(Color.WHITE);

                switch (btn.getText()) {
                    case "조회" -> btn.setBackground(primary);
                    case "초기화" -> btn.setBackground(neutral);
                    case "출고 처리" -> btn.setBackground(warning);
                    case "변경 저장" -> btn.setBackground(primary.darker());
                    case "출고 완료 확인" -> btn.setBackground(danger);
                }
            }
        }

        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadShipmentLogs();
        setVisible(true);
    }

    private void loadShipmentLogs() {
        model = new DefaultTableModel(
                viewShipmentLogOnly ?
                        new String[] { "ID", "품목명", "중량", "수량", "단가", "총 가격", "배송 주소", "출고 상태", "담당자 이름", "최종 수정일" }
                        : new String[] { "ID", "품목명", "중량", "수량", "단가", "총 가격", "배송 주소", "카테고리", "유통기한", "최종 수정일" },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return viewShipmentLogOnly && (column == 7 || column == 8 || column == 9);
            }
        };

        table.setModel(model);
        table.setRowHeight(24);
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        table.setGridColor(new Color(220, 220, 220));

        if (viewShipmentLogOnly) {
            String[] statusOptions = { "승인대기중", "승인완료" };
            JComboBox<String> statusComboBox = new JComboBox<>(statusOptions);
            table.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(statusComboBox));
        }

        model.setRowCount(0);

        try {
            Connection conn = DBManager.getConnection();
            StringBuilder sql = new StringBuilder();

            if (viewShipmentLogOnly) {
                sql.append("SELECT * FROM shipment_log WHERE 1=1");
            } else {
                sql.append("SELECT * FROM inventory WHERE 1=1");
            }

            if (!searchNameField.getText().trim().isEmpty()) {
                sql.append(" AND item_name LIKE ?");
            }
            if (!searchDestinationField.getText().trim().isEmpty()) {
                sql.append(" AND ").append(viewShipmentLogOnly ? "destination" : "location").append(" LIKE ?");
            }
            String status = statusFilterBox.getSelectedItem().toString();
            if (viewShipmentLogOnly && !"전체".equals(status)) {
                sql.append(" AND status = ?");
            }

            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            int index = 1;
            if (!searchNameField.getText().trim().isEmpty()) {
                pstmt.setString(index++, "%" + searchNameField.getText().trim() + "%");
            }
            if (!searchDestinationField.getText().trim().isEmpty()) {
                pstmt.setString(index++, "%" + searchDestinationField.getText().trim() + "%");
            }
            if (viewShipmentLogOnly && !"전체".equals(status)) {
                pstmt.setString(index++, status);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int qty = rs.getInt("quantity");
                long price = Math.round(rs.getDouble("price"));
                long totalPrice = price * qty;

                if (viewShipmentLogOnly) {
                    model.addRow(new Object[] { rs.getInt("id"), rs.getString("item_name"), rs.getString("weight"), qty,
                            price + "원", totalPrice + "원", rs.getString("destination"), rs.getString("status"),
                            rs.getString("drafter"), rs.getString("shipment_date") });
                } else {
                    model.addRow(new Object[] { rs.getInt("id"), rs.getString("item_name"), rs.getString("weight"), qty,
                            price + "원", totalPrice + "원", rs.getString("location"), rs.getString("category"),
                            rs.getString("expiration_date"), rs.getString("last_updated") });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

	private void saveChanges() {
		try {
			Connection conn = DBManager.getConnection();

			for (int i = 0; i < model.getRowCount(); i++) {
				int id = (int) model.getValueAt(i, 0);
				String status = model.getValueAt(i, 7).toString();
				String drafter = model.getValueAt(i, 8).toString();
				String lastUpdated = model.getValueAt(i, 9).toString();

				PreparedStatement pstmt = conn.prepareStatement(
					"UPDATE shipment_log SET status = ?, drafter = ?, shipment_date = ? WHERE id = ?"
				);
				pstmt.setString(1, status);
				pstmt.setString(2, drafter);  // ✅ 수정됨
				pstmt.setString(3, lastUpdated);
				pstmt.setInt(4, id);
				pstmt.executeUpdate();
			}

			JOptionPane.showMessageDialog(this, "변경사항이 저장되었습니다.");

		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "저장 실패: " + e.getMessage());
		}
	}

	private void handleShipment() {
		int row = table.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "출고할 항목을 선택하세요.");
			return;
		}

		try {
			String itemName = table.getValueAt(row, 1).toString();
			int currentQty = Integer.parseInt(table.getValueAt(row, 3).toString());

			String priceStr = table.getValueAt(row, 4).toString().replace("원", "").replace(",", "").trim();
			double price = Double.parseDouble(priceStr);

			String inputQty = JOptionPane.showInputDialog(this, "출고 수량 (남은 수량: " + currentQty + "):");
			if (inputQty == null)
				return;

			String destination = JOptionPane.showInputDialog(this, "출고지 입력:");
			if (destination == null)
				return;

			int shipQty = Integer.parseInt(inputQty);
			if (shipQty <= 0 || shipQty > currentQty) {
				JOptionPane.showMessageDialog(this, "출고 수량이 올바르지 않습니다.");
				return;
			}

			Connection conn = DBManager.getConnection();
			String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
			String weight = table.getValueAt(row, 2).toString();

			// ✅ 드래프터 이름 최신 값으로 반영
			ConfigManager.loadConfigFromFile();
			String admin = ConfigManager.getAdminName().trim();
			if (admin.isEmpty()) admin = "인하공전";

			PreparedStatement logStmt = conn.prepareStatement(
				"INSERT INTO shipment_log (item_name, weight, quantity, price, total_price, destination, status, drafter, shipment_date) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS
			);
			logStmt.setString(1, itemName);
			logStmt.setString(2, weight);
			logStmt.setInt(3, shipQty);
			logStmt.setDouble(4, price);
			logStmt.setDouble(5, price * shipQty);
			logStmt.setString(6, destination);
			logStmt.setString(7, "승인대기중");
			logStmt.setString(8, "관리자: " + admin); // ✅ 수정됨
			logStmt.setString(9, today);
			logStmt.executeUpdate();

			ResultSet generatedKeys = logStmt.getGeneratedKeys();
			int shipmentId = -1;
			if (generatedKeys.next()) {
				shipmentId = generatedKeys.getInt(1);
			}

			if (shipmentId != -1) {
				LocalDate startDate = LocalDate.now();
				LocalDate expectedArrival = startDate.plusDays(3);

				PreparedStatement deliveryStmt = conn.prepareStatement(
					"INSERT INTO delivery_status (shipment_id, quantity, start_date, expected_arrival, destination) VALUES (?, ?, ?, ?, ?)"
				);
				deliveryStmt.setInt(1, shipmentId);
				deliveryStmt.setInt(2, shipQty);
				deliveryStmt.setDate(3, java.sql.Date.valueOf(startDate));
				deliveryStmt.setDate(4, java.sql.Date.valueOf(expectedArrival));
				deliveryStmt.setString(5, destination);
				deliveryStmt.executeUpdate();
			}

			int rowId = Integer.parseInt(table.getValueAt(row, 0).toString());
			if (shipQty == currentQty) {
				PreparedStatement delStmt = conn.prepareStatement("DELETE FROM inventory WHERE id = ?");
				delStmt.setInt(1, rowId);
				delStmt.executeUpdate();
			} else {
				PreparedStatement updateStmt = conn.prepareStatement("UPDATE inventory SET quantity = ? WHERE id = ?");
				updateStmt.setInt(1, currentQty - shipQty);
				updateStmt.setInt(2, rowId);
				updateStmt.executeUpdate();
			}

			JOptionPane.showMessageDialog(this, "출고 완료!");
			loadShipmentLogs();

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "출고 실패: " + e.getMessage());
		}
	}
}