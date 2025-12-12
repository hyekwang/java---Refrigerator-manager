package project;

import javax.swing.*;

public class MenuUtil {
    public static JMenuBar createMenu(JFrame currentFrame) {
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("메뉴");
        JMenuItem mainMenuItem = new JMenuItem("메인 메뉴로");
        JMenuItem arrivalItem = new JMenuItem("입고 관리");
        JMenuItem shipmentItem = new JMenuItem("출고 처리");
        JMenuItem inventoryItem = new JMenuItem("재고 현황");
        JMenuItem deliveryItem = new JMenuItem("배송 상태");
        JMenuItem configItem = new JMenuItem("환경 설정");
        JMenuItem exitItem = new JMenuItem("종료");

        // 메뉴 이벤트 처리
        mainMenuItem.addActionListener(e -> {
            currentFrame.dispose();
            new MainMenu();
        });

        arrivalItem.addActionListener(e -> {
            currentFrame.dispose();
            new ArrivalLogFrame();
        });

        shipmentItem.addActionListener(e -> {
            currentFrame.dispose();
            new ShipmentProcessFrame();
        });

        inventoryItem.addActionListener(e -> {
            currentFrame.dispose();
            new InventoryStatusFrame();
        });

        deliveryItem.addActionListener(e -> {
            currentFrame.dispose();
            new DeliveryStatusFrame();
        });

        configItem.addActionListener(e -> {
            currentFrame.dispose();   // ✅ 현재 창 닫고
            new ConfigFrame();       // ✅ 환경설정 창 열기
        });

        exitItem.addActionListener(e -> System.exit(0));

        // 메뉴 구성
        menu.add(mainMenuItem);
        menu.add(arrivalItem);
        menu.add(shipmentItem);
        menu.add(inventoryItem);
        menu.add(deliveryItem);
        menu.add(configItem);  // ✅ 환경 설정 항목 추가
        menu.addSeparator();
        menu.add(exitItem);

        menuBar.add(menu);
        return menuBar;
    }
}
