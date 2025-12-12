// DB 초기화 및 테이블 생성용 Java 코드
package project;

import java.sql.*;

public class DBManager {

	private static Connection conn;

	public static Connection getConnection() {
		try {
			if (conn == null || conn.isClosed()) {
				Class.forName("com.mysql.cj.jdbc.Driver");
				conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/inventory_system?serverTimezone=UTC",
						"root", "rootroot");
			}
			return conn;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public static void initDatabase() {
		try (Connection conn = getConnection()) {
			Statement stmt = conn.createStatement();

			// ✅ 통합 inventory 테이블
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS inventory (" + "id INTEGER PRIMARY KEY AUTO_INCREMENT,"
					+ "item_name VARCHAR(100) NOT NULL," + "weight VARCHAR(50)," + "quantity INTEGER NOT NULL,"
					+ "price DOUBLE," + "location VARCHAR(100)," + "category VARCHAR(50)," + "expiration_date DATE,"
					+ "last_updated DATE" + ");");

			// ✅ 출고 기록 (문서번호, 출고일, 출고지 등)
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS shipment_log (" + "id INTEGER PRIMARY KEY AUTO_INCREMENT,"
					+ "item_name VARCHAR(100) NOT NULL," + "weight VARCHAR(50)," + "quantity INTEGER NOT NULL,"
					+ "price DOUBLE," + "total_price DOUBLE," + "destination VARCHAR(200),"
					+ "status VARCHAR(20) DEFAULT '승인대기중'," + "drafter VARCHAR(50) DEFAULT '관리자',"
					+ "shipment_date DATE" + ");");

			// ✅ 배송 상태 테이블
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS delivery_status (" + "id INTEGER PRIMARY KEY AUTO_INCREMENT,"
					+ "shipment_id INTEGER," + "quantity INTEGER NOT NULL," + "start_date DATE,"
					+ "expected_arrival DATE," + "status VARCHAR(50) DEFAULT '배송 중'," + "destination VARCHAR(100),"
					+ "FOREIGN KEY (shipment_id) REFERENCES shipment_log(id)" + ");");

			System.out.println("📦 DB 초기화 완료!");

		} catch (SQLException e) {
			System.out.println("❌ DB 초기화 실패: " + e.getMessage());
		}
	}
}