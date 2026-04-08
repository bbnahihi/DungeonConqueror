import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class UI {
    
    GamePanel gp;
    
    // Khai báo Font chữ để dùng chung
    Font arial_30;
    Font arial_60B;
    
    // Biến cho màn hình Menu
    public BufferedImage titleBg;
    public int titleBlinkCounter = 0;

    public UI(GamePanel gp) {
        this.gp = gp;
        
        // Khởi tạo Font chữ
        arial_30 = new Font("Arial", Font.BOLD, 30);
        arial_60B = new Font("Arial", Font.BOLD, 60);

        // Nạp ảnh nền Menu (Nếu không có file cũng không sao, game tự báo lỗi và dùng nền đen)
        try {
            titleBg = ImageIO.read(getClass().getResourceAsStream("/res/title_bg.png"));
        } catch (Exception e) {
            System.out.println("Lưu ý: Không tìm thấy ảnh title_bg.png!");
        }
    }

    // ==========================================
    // 1. VẼ GIAO DIỆN KHI ĐANG CHƠI (MÁU, CẤP ĐỘ)
    // ==========================================
    public void draw(Graphics2D g2) {
        // Vẽ chữ Màn chơi
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        g2.drawString("MÀN CHƠI: " + gp.currentLevel, 20, 30);
        
        // Vẽ chữ HP
        g2.drawString("HP: ", 20, 65);
        
        // Vẽ khung nền thanh máu (Màu xám)
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(60, 45, 150, 20); 
        
        // Tính toán chiều dài thanh máu hiện tại
        double oneScale = 150.0 / gp.player.maxHp; 
        double hpBarWidth = oneScale * gp.player.hp;
        
        // Vẽ thanh máu (Màu đỏ)
        g2.setColor(Color.RED);
        if (hpBarWidth > 0) {
            g2.fillRect(60, 45, (int)hpBarWidth, 20); 
        }

       // Thanh Hồi Chiêu (Bên dưới thanh máu)
        g2.setColor(Color.WHITE);
        g2.drawString("SKILL (SPACE): ", 20, 100);
        
        // ĐÃ FIX: Đẩy gốc tọa độ X của thanh hồi chiêu từ 150 sang 220
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(220, 85, 100, 15); 
        
        // Tính toán độ dài thanh hồi chiêu (Xanh lơ = Sẵn sàng, Vàng = Đang hồi)
        if (gp.player.skillCooldown == 0) {
            g2.setColor(Color.CYAN);
            g2.fillRect(220, 85, 100, 15);
            // ĐÃ FIX: Đẩy gốc tọa độ X của chữ thông báo từ 260 sang 330
            g2.drawString("SẴN SÀNG!", 330, 100);
        } else {
            g2.setColor(Color.ORANGE);
            double cdScale = 100.0 / gp.player.skillMaxCooldown;
            double currentCd = 100 - (cdScale * gp.player.skillCooldown);
            g2.fillRect(220, 85, (int)currentCd, 15);
        }
        
        // Vẽ viền trắng cho đẹp
        g2.setColor(Color.WHITE);
        g2.drawRect(60, 45, 150, 20);
    }

    // ==========================================
    // 2. VẼ MÀN HÌNH MENU CHÍNH
    // ==========================================
    // ==========================================
    // 2. VẼ MÀN HÌNH MENU CHÍNH (CHỌN CLASS)
    // ==========================================
    public void drawTitleScreen(Graphics2D g2) {
        // Vẽ ảnh nền (Hoặc nền đen nếu không có ảnh)
        if (titleBg != null) {
            g2.drawImage(titleBg, 0, 0, gp.screenWidth, gp.screenHeight, null);
        } else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        // Logic chữ nhấp nháy
        titleBlinkCounter++;
        if (titleBlinkCounter < 30) { 
            
            g2.setFont(arial_30);
            String text1 = "NHẤN SỐ 1: CHỌN XẠ THỦ (SÚNG)";
            String text2 = "NHẤN SỐ 2: CHỌN KIẾM SĨ (DAO)";
            
            // --- TÍNH TOÁN X, Y CHO DÒNG 1 ---
            int length1 = (int) g2.getFontMetrics().getStringBounds(text1, g2).getWidth();
            int x = gp.screenWidth / 2 - length1 /2;
            int y = gp.screenHeight - 120; // Đẩy lên cao hơn một chút để có chỗ cho 2 dòng
            
            // Vẽ bóng đổ Dòng 1
            g2.setColor(Color.BLACK);
            g2.drawString(text1, x + 3, y + 3);
            // Vẽ chữ trắng Dòng 1
            g2.setColor(Color.WHITE);
            g2.drawString(text1, x, y);
            
            // --- TÍNH TOÁN X, Y CHO DÒNG 2 ---
            int length2 = (int) g2.getFontMetrics().getStringBounds(text2, g2).getWidth();
            int x2 = gp.screenWidth / 2 - length2 / 2; // Căn giữa riêng cho dòng 2 vì độ dài chữ khác nhau
            int y2 = y + 50; // Cách dòng trên 50 pixel
            
            // Vẽ bóng đổ Dòng 2
            g2.setColor(Color.BLACK);
            g2.drawString(text2, x2 + 3, y2 + 3);
            // Vẽ chữ trắng Dòng 2
            g2.setColor(Color.WHITE);
            g2.drawString(text2, x2, y2);
            
        } else if (titleBlinkCounter >= 60) { 
            titleBlinkCounter = 0; 
        }
    }

    // ==========================================
    // 3. VẼ MÀN HÌNH TẠM DỪNG
    // ==========================================
    public void drawPauseScreen(Graphics2D g2) {
        // Phủ lớp đen mờ lên toàn màn hình
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        
        g2.setFont(arial_60B);
        g2.setColor(Color.WHITE);
        
        String text = "TẠM DỪNG";
        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth / 2 - length / 2;
        int y = gp.screenHeight / 2;
        
        g2.drawString(text, x, y);
    }

    // ==========================================
    // 4. VẼ MÀN HÌNH GAME OVER
    // ==========================================
    public void drawGameOverScreen(Graphics2D g2) {
        // Phủ lớp đen mờ
        g2.setColor(new Color(0, 0, 0, 150)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        // Chữ GAME OVER màu đỏ
        g2.setFont(arial_60B);
        g2.setColor(Color.RED);
        String text = "GAME OVER";
        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth / 2 - length / 2;
        int y = gp.screenHeight / 2;
        
        // Bóng đổ
        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 3, y + 3);
        // Chữ chính
        g2.setColor(Color.RED);
        g2.drawString(text, x, y);

        // Chữ hướng dẫn chơi lại
        g2.setFont(arial_30);
        g2.setColor(Color.WHITE);
        text = "NHẤN R ĐỂ CHƠI LẠI";
        length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        x = gp.screenWidth / 2 - length / 2;
        y = gp.screenHeight / 2 + 100;
        
        g2.drawString(text, x, y);
    }
    // ==========================================
    // 5. VẼ MÀN HÌNH CHIẾN THẮNG
    // ==========================================
    public void drawGameWinScreen(Graphics2D g2) {
        // Phủ một lớp đen mờ lên toàn màn hình
        g2.setColor(new Color(0, 0, 0, 150)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        // Vẽ dòng chữ CHÚC MỪNG CHIẾN THẮNG
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 45F));
        String text = "CHÚC MỪNG CHIẾN THẮNG!";
        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth / 2 - length / 2;
        int y = gp.screenHeight / 2 - 50; // Đẩy lên cao một chút
        
        // Vẽ bóng đổ đen
        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 3, y + 3);
        
        // Vẽ chữ chính màu Vàng (Gold)
        g2.setColor(Color.YELLOW); 
        g2.drawString(text, x, y);

        // Vẽ dòng chữ hướng dẫn
        g2.setFont(arial_30);
        g2.setColor(Color.WHITE);
        text = "NHẤN ENTER ĐỂ VỀ MENU";
        length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        x = gp.screenWidth / 2 - length / 2;
        y = gp.screenHeight / 2 + 50;
        
        g2.drawString(text, x, y);
    }
}