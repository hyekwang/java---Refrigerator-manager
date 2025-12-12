package project;

import java.io.*;
import java.util.Properties;

public class ConfigManager {
    private static String adminId = "ChaJunho0516";        // ✅ 아이디 기본값
    private static String adminPassword = "Junho123";  // ✅ 비밀번호 기본값
    private static String adminName = "인하공전";            // 표시용 이름
    private static int windowWidth = 1280;
    private static int windowHeight = 720;

    private static final String CONFIG_FILE = "config.properties";

    // ✅ getter & setter
    public static String getAdminId() {
        return adminId;
    }

    public static void setAdminId(String id) {
        adminId = id;
    }

    public static String getAdminPassword() {
        return adminPassword;
    }

    public static void setAdminPassword(String pw) {
        adminPassword = pw;
    }

    public static String getAdminName() {
        return adminName;
    }

    public static void setAdminName(String name) {
        adminName = name;
    }

    public static int getWindowWidth() {
        return windowWidth;
    }

    public static int getWindowHeight() {
        return windowHeight;
    }

    public static void setResolution(int width, int height) {
        windowWidth = width;
        windowHeight = height;
    }

    // ✅ 설정을 파일로 저장
    public static void saveConfigToFile() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            writer.write("adminId=" + adminId + "\n");
            writer.write("adminPassword=" + adminPassword + "\n");
            writer.write("adminName=" + adminName + "\n");
            writer.write("width=" + windowWidth + "\n");
            writer.write("height=" + windowHeight + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ✅ 설정을 파일에서 불러오기
    public static void loadConfigFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CONFIG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("adminId=")) {
                    adminId = line.substring("adminId=".length()).trim();
                } else if (line.startsWith("adminPassword=")) {
                    adminPassword = line.substring("adminPassword=".length()).trim();
                } else if (line.startsWith("adminName=")) {
                    adminName = line.substring("adminName=".length()).trim();
                } else if (line.startsWith("width=")) {
                    windowWidth = Integer.parseInt(line.substring("width=".length()).trim());
                } else if (line.startsWith("height=")) {
                    windowHeight = Integer.parseInt(line.substring("height=".length()).trim());
                }
            }
        } catch (IOException e) {
            // 파일 없을 경우 기본값 사용
        }
    }
}
