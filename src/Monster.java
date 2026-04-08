import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Monster extends Entity {
    
    GamePanel gp;
    public int hp; 
    public int type; // 1 = Cận chiến, 2 = Bắn xa
    public int shootCooldown = 0; 
    
    private boolean lookLeft = false; // Dùng để lật ảnh

    public Monster(GamePanel gp, int startX, int startY, int type) {
        this.gp = gp;
        this.x = startX; // Tọa độ trên Thế giới
        this.y = startY; // Tọa độ trên Thế giới
        this.type = type;
        
        // CHỈ SỐ DỰA THEO LOẠI QUÁI
        // Thêm Type 3 vào logic chỉ số
        if (type == 1) {
            this.speed = 2;
            this.hp = 3;
        } else if (type == 2) {
            this.speed = 1; 
            this.hp = 2;    
        } else if (type == 3) { // TRÙM CUỐI
            this.speed = 3;     // Chạy nhanh
            this.hp = 100;      // 100 máu
        }
        
        solidArea = new Rectangle(0, 0, gp.tileSize, gp.tileSize);
        getMonsterImage();
    }

    public void getMonsterImage() {
        try {
            if (type == 1) {
                image1 = ImageIO.read(getClass().getResourceAsStream("/res/monster_1_1.png"));
                image2 = ImageIO.read(getClass().getResourceAsStream("/res/monster_1_2.png"));
            }
            if (type == 2) {
                image1 = ImageIO.read(getClass().getResourceAsStream("/res/monster_2_1.png"));
                image2 = ImageIO.read(getClass().getResourceAsStream("/res/monster_2_2.png"));
            }
            else if (type == 3) {
                // Giả sử ảnh Boss đặt trong /res/boss/ và tên là boss1.png, boss2.png
                image1 = ImageIO.read(getClass().getResourceAsStream("/res/boss/boss1.png"));
                image2 = ImageIO.read(getClass().getResourceAsStream("/res/boss/boss2.png"));
                
                // Nếu Boss không có ảnh bắn riêng, ta dùng ảnh di chuyển làm ảnh bắn
                
                
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void update() {
        // --- 1. AI DI CHUYỂN BÁM THEO NGƯỜI CHƠI ---
        if (this.x < gp.player.x) {
            x += speed;
            lookLeft = false; // Đang đi sang phải -> Không lật
        } else if (this.x > gp.player.x) {
            x -= speed;
            lookLeft = true;  // Đang đi sang trái -> Lật mặt lại
        }

        if (this.y < gp.player.y) y += speed;
        else if (this.y > gp.player.y) y -= speed;

        // --- 2. LOGIC HOẠT ẢNH BƯỚC ĐI ---
        spriteCounter++;
        if (spriteCounter > 15) {
            if (spriteNum == 1) {
                spriteNum = 2;
            } else if (spriteNum == 2) {
                spriteNum = 1;
            }
            spriteCounter = 0; 
        }

        // --- 3. AI BẮN SÚNG (Dành cho quái Type 2) ---
        if (type == 2) {
            if (shootCooldown == 0) {
                int startX = x + gp.tileSize / 2;
                int startY = y + gp.tileSize / 2;
                // Nhắm thẳng vào tọa độ thực của người chơi
                int targetX = gp.player.x + gp.tileSize / 2;
                int targetY = gp.player.y + gp.tileSize / 2;
                
                Bullet b = new Bullet(gp, startX, startY, targetX, targetY, false, 1);
                gp.bulletList.add(b);
                
                shootCooldown = 70; 
            }
            if (shootCooldown > 0) shootCooldown--;
        }

        else if (type == 3) {
            // BOSS BẮN TỎA 8 HƯỚNG
            if (shootCooldown == 0) {
                // Tâm của Boss (Vì Boss to 2x2 ô nên cộng nguyên 1 tileSize)
                int startX = x + gp.tileSize;
                int startY = y + gp.tileSize;
                
                for(int i = 0; i < 8; i++) {
                    double angle = Math.PI / 4 * i; // Góc tỏa 45 độ
                    int tX = (int) (startX + Math.cos(angle) * 100);
                    int tY = (int) (startY + Math.sin(angle) * 100);
                    
                    Bullet b = new Bullet(gp, startX, startY, tX, tY, false,1);
                    gp.bulletList.add(b);
                }
                shootCooldown = 90; // Cứ 1.5 giây nhả đạn 1 lần
            }
            if (shootCooldown > 0) shootCooldown--;
        }
    }

    public void draw(Graphics2D g2) {
        // --- CÔNG THỨC CUỘN CAMERA ---
        int screenX = x - gp.player.x + gp.player.screenX;
        int screenY = y - gp.player.y + gp.player.screenY;

        // CHỌN ẢNH VÀ LẬT HƯỚNG
        BufferedImage imageToDraw = null;
        if (spriteNum == 1) imageToDraw = image1;
        if (spriteNum == 2) imageToDraw = image2;

        // Lấy kích thước thật của thực thể (Type 3 là Boss to gấp đôi)
        int size = (type == 3) ? gp.tileSize * 2 : gp.tileSize;

        int drawX = screenX;
        int drawY = screenY;
        int drawWidth = size;
        int drawHeight = size;

        // Xử lý lật mặt
        if (lookLeft == true) {
            drawX = screenX + drawWidth; // Cộng thêm width thực tế
            drawWidth = -drawWidth; 
        }

        // CHỈ VẼ NẾU QUÁI VẬT NẰM LỌT TRONG MÀN HÌNH (Tối ưu game chạy mượt hơn)
        // ĐÃ FIX: Dùng biến 'size' thay vì cứng 'gp.tileSize' để tính toán Hitbox camera
        if (x + size > gp.player.x - gp.player.screenX &&
            x - size < gp.player.x + gp.player.screenX &&
            y + size > gp.player.y - gp.player.screenY &&
            y - size < gp.player.y + gp.player.screenY) {
            
            if (imageToDraw != null) {
                g2.drawImage(imageToDraw, drawX, drawY, drawWidth, drawHeight, null);
            } else {
                // ĐÃ FIX: Vẽ hình hộp dự phòng với đúng kích thước 'size' và thêm màu cho Boss
                if (type == 1) g2.setColor(Color.RED);
                else if (type == 2) g2.setColor(Color.MAGENTA);
                else if (type == 3) g2.setColor(Color.ORANGE); 
                
                g2.fillRect(screenX, screenY, size, size); 
            }
        }
    }

    // Hitbox vẫn dùng tọa độ Thế giới để tính toán đạn bắn chuẩn xác
    public Rectangle getBounds() {
        int size = (type == 3) ? gp.tileSize * 2 : gp.tileSize;
        return new Rectangle(x, y, size, size);
    }
}