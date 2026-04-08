
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.AlphaComposite; // Để làm mờ ảnh
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO; // Công cụ đọc file ảnh


public class Player extends Entity {
    
    GamePanel gp;
    KeyHandler keyH;
    MouseHandler mouseH; 
    
    int shootCooldown = 0; 

    // Biến lưu góc chém của Kiếm Sĩ
    public double meleeAttackAngle = 0;
    // --- MỚI: CHỈ SỐ SINH LỰC ---
    public int maxHp = 5; // Máu tối đa
    public int hp = maxHp; // Máu hiện tại
    
    // --- MỚI: TRẠNG THÁI BẤT TỬ TẠM THỜI ---
    public boolean invincible = false;
    public int invincibleCounter = 0;

    // THÔNG SỐ CLASS NHÂN VẬT
    public int classType = 0; // 0: Súng, 1: Dao
    public int gunDamage = 1; // Máu quái trừ 1
    public int meleeDamage = 3; // Máu quái trừ 3

    // THÔNG SỐ ĐÁNH CẬN CHIẾN
    public boolean isMeleeAttacking = false;
    public int meleeAttackCounter = 0;
    public Rectangle meleeHitbox = new Rectangle(0, 0, 0, 0); // Vùng sát thương của Dao

    // THÔNG SỐ CHIÊU CUỐI (ULTIMATE SKILL)
    public int skillCooldown = 0; // Thời gian chờ để dùng lại chiêu (Phím SPACE)
    public int skillMaxCooldown = 300; // 5 giây (60 fps * 5)

    public boolean collisionOn = false;
    

    // --- MỚI: TỌA ĐỘ CAMERA LUÔN CỐ ĐỊNH Ở GIỮA MÀN HÌNH ---
    public final int screenX;
    public final int screenY;

    public Player(GamePanel gp, KeyHandler keyH, MouseHandler mouseH) {
        this.gp = gp;
        this.keyH = keyH;
        this.mouseH = mouseH; 
        
        // Tính toán để điểm vẽ nhân vật luôn nằm ở chính giữa khung hình
        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);

        setDefaultValues();
        getPlayerImage(); 
    }


    public void getPlayerImage() {
        try {
            image1 = ImageIO.read(getClass().getResourceAsStream("/res/player_1.png"));
            image2 = ImageIO.read(getClass().getResourceAsStream("/res/player_2.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Lỗi: Không tìm thấy file player_1.png hoặc player_2.png!");
        }
    }
    public void setDefaultValues() {
        // Tọa độ thật: Xuất hiện ở ô đất trống (Cột 25, Hàng 25) của bản đồ thế giới 50x50
        x = gp.tileSize * 15; 
        y = gp.tileSize * 15;
        speed = 4;
        solidArea = new Rectangle(8, 16, 32, 32); 
    }

    public void update() {
        
        // ==========================================
        // KHỐI 1: CÁC BỘ ĐẾM THỜI GIAN (LUÔN CHẠY)
        // (Phải để ngoài cùng, không nằm trong bất kỳ if nào khác)
        // ==========================================
        
        // 1.1 Tắt trạng thái bất tử sau 1 giây (60 frame)
        if (invincible == true) {
            invincibleCounter++;
            if (invincibleCounter > 60) { 
                invincible = false;
                invincibleCounter = 0;
            }
        }

        // 1.2 Giảm thời gian hồi chiêu liên tục mỗi khung hình
        if (shootCooldown > 0) {
            shootCooldown--;
        }
        
        if (skillCooldown > 0) {
            skillCooldown--;
        }

        // 1.3 Xử lý trong lúc đang vung dao (15 khung hình)
        if (isMeleeAttacking == true) {
            
            // TẠO VÙNG BẢO VỆ TẠM THỜI (Quanh người chơi)
            // Kích thước này nên to hơn một chút để dễ chặn đạn hơn
            int shieldSize = gp.tileSize * 3; 
            Rectangle shieldArea = new Rectangle(x + 24 - shieldSize/2, y + 24 - shieldSize/2, shieldSize, shieldSize);

            for (int i = 0; i < gp.bulletList.size(); i++) {
                Bullet b = gp.bulletList.get(i);
                
                // ĐIỀU KIỆN CHẶN ĐẠN: 
                // 1. Đạn của Quái (isPlayerBullet == false)
                // 2. Viên đạn đang nằm trong vùng vung kiếm
                if (b.isPlayerBullet == false && shieldArea.intersects(b.getBounds())) {
                    
                    gp.playSE(2); // Phát tiếng "keng" khi chặn được đạn
                    // gp.generateParticles(b.x, b.y); // Hiệu ứng nổ đạn
                    
                    gp.bulletList.remove(i); 
                    i--; 
                }
            }

            meleeAttackCounter++;
            if (meleeAttackCounter > 15) { 
                isMeleeAttacking = false;
                meleeAttackCounter = 0;
                meleeHitbox.setBounds(0, 0, 0, 0); 
            }
        }
       // ==========================================
        // KHỐI 2: DI CHUYỂN & VA CHẠM (WASD) - TỐI ƯU MƯỢT MÀ
        // ==========================================
        boolean isMoving = false;
        
        if (gp.keyH.upPressed || gp.keyH.downPressed || gp.keyH.leftPressed || gp.keyH.rightPressed) {
            isMoving = true;
        }

        if (isMoving == true) {
            int oldX = x;
            int oldY = y;

            // --- KIỂM TRA TRỤC X TRƯỚC ---
            if (gp.keyH.leftPressed) x -= speed;
            else if (gp.keyH.rightPressed) x += speed;

            collisionOn = false;
            gp.cChecker.checkTile(this);
            if (collisionOn == true) {
                x = oldX; 
            }

            // --- KIỂM TRA TRỤC Y SAU ---
            if (gp.keyH.upPressed) y -= speed;
            else if (gp.keyH.downPressed) y += speed;

            collisionOn = false;
            gp.cChecker.checkTile(this);
            if (collisionOn == true) {
                y = oldY; 
            }
            
            // ==========================================
            // KHÔI PHỤC HOẠT ẢNH BƯỚC ĐI (ANIMATION)
            // ==========================================
            spriteCounter++;
            if (spriteCounter > 12) { // Cứ sau 12 khung hình thì đổi ảnh 1 lần
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else if (spriteNum == 2) {
                    spriteNum = 1;
                }
                spriteCounter = 0; 
            }
        } 
        else {
            // Nâng cao: Khi người chơi nhả phím (đứng im), đưa nhân vật về tư thế đứng thẳng
            spriteNum = 1; 
        }

        // ==========================================
        // KHỐI 3: ĐÁNH THƯỜNG (CLICK CHUỘT TRÁI)
        // ==========================================
        int targetWorldX = gp.mouseH.mouseX + x - screenX;
        int targetWorldY = gp.mouseH.mouseY + y - screenY;

        if (gp.mouseH.pressed == true && shootCooldown == 0) {
            
            // XẠ THỦ (Bắn thường)
            if (classType == 0) {
                // Truyền gunDamage vào đạn thường (Mặc định là 1)
                Bullet newBullet = new Bullet(gp, x + 24, y + 24, targetWorldX, targetWorldY, true, gunDamage);
                gp.bulletList.add(newBullet);
                gp.playSE(1); 
                shootCooldown = 12; 
            }
            // KIẾM SĨ
            else if (classType == 1 && isMeleeAttacking == false) {
                isMeleeAttacking = true;
                gp.playSE(2); 
                
                int attackRange = gp.tileSize * 2; // Tầm chém (Bán kính hình nón = 2 ô)
                double coneAngle = Math.PI / 2;    // Độ rộng nón chém: 90 độ (PI/2 Radian)
                
                // TÍNH TOÁN VÀ LƯU LẠI GÓC TỪ NHÂN VẬT ĐẾN CHUỘT
                meleeAttackAngle = Math.atan2(targetWorldY - (y + 24), targetWorldX - (x + 24));
                
                shootCooldown = 25; 

                // Xử lý sát thương hình nón
                for (int i = 0; i < gp.monsterList.size(); i++) {
                    Monster m = gp.monsterList.get(i);
                    
                    // Tâm của con quái vật
                    int mCenterX = m.x + gp.tileSize / 2;
                    int mCenterY = m.y + gp.tileSize / 2;

                    // 1. Tính Khoảng Cách (Pytago)
                    double distance = Math.sqrt(Math.pow(mCenterX - (x + 24), 2) + Math.pow(mCenterY - (y + 24), 2));

                    // 2. Tính Góc từ Nhân vật đến Quái vật
                    double angleToMonster = Math.atan2(mCenterY - (y + 24), mCenterX - (x + 24));

                    // 3. Tính Độ Lệch Góc (chuẩn hóa về khoảng -PI đến PI)
                    double angleDifference = angleToMonster - meleeAttackAngle;
                    while (angleDifference <= -Math.PI) angleDifference += Math.PI * 2;
                    while (angleDifference > Math.PI) angleDifference -= Math.PI * 2;

                    // 4. KIỂM TRA: Quái có nằm trong "Khoảng cách" VÀ nằm trong "Góc 90 độ" không?
                    if (distance <= attackRange && Math.abs(angleDifference) <= coneAngle / 2.0) {
                        m.hp -= meleeDamage; 
                        
                        if (m.hp <= 0) {
                            // gp.generateParticles(m.x, m.y); // Bỏ // nếu bạn dùng hiệu ứng hạt
                            gp.playSE(2); 
                            gp.monsterList.remove(i);
                            i--;
                        }
                    }
                }
            }
        }

        // ==========================================
        // KHỐI 4: CHIÊU CUỐI - SKILL (PHÍM SPACE)
        // ==========================================
        if (gp.keyH.spacePressed == true && skillCooldown == 0) {
            
            gp.keyH.spacePressed = false; // Xóa trạng thái phím để không bị dính chưởng

            // XẠ THỦ (Chiêu cuối)
            if (classType == 0) {
                int ultiBullets = 24; // Tăng lên 24 viên (Hoặc 36 viên tùy bạn)
                int ultiDamage = gunDamage * 3; // Sát thương gấp 3 lần đạn thường!

                for (int i = 0; i < ultiBullets; i++) {
                    // CÔNG THỨC TOÁN CHUẨN: Chia đều 360 độ (2 * PI) cho số lượng đạn
                    double angle = (Math.PI * 2) / ultiBullets * i; 
                    
                    int tX = (int) (x + 24 + Math.cos(angle) * 100);
                    int tY = (int) (y + 24 + Math.sin(angle) * 100);
                    
                    // Truyền ultiDamage vào đạn
                    Bullet newBullet = new Bullet(gp, x + 24, y + 24, tX, tY, true, ultiDamage);
                    gp.bulletList.add(newBullet);
                }
                gp.playSE(3);
            }
            // KIẾM SĨ
            else if (classType == 1) {
                isMeleeAttacking = true;
                meleeAttackCounter = 0; // Đặt lại bộ đếm vẽ nhát chém
                gp.playSE(4);
                int ultimateSize = gp.tileSize * 8;
                meleeHitbox.setBounds(x + 24 - ultimateSize / 2, y + 24 - ultimateSize / 2, ultimateSize, ultimateSize);
                
                // Gây sát thương diện rộng
                for (int i = 0; i < gp.monsterList.size(); i++) {
                    Monster m = gp.monsterList.get(i);
                    if (meleeHitbox.intersects(m.getBounds())) {
                        m.hp -= (meleeDamage + 2); // Chiêu cuối sát thương cực to
                        if (m.hp <= 0) {
                            // gp.generateParticles(m.x, m.y); 
                            gp.playSE(2); 
                            gp.monsterList.remove(i);
                            i--;
                        }
                    }
                }
            }
            
            skillCooldown = skillMaxCooldown; // Bắt đầu tính giờ hồi chiêu (ví dụ 300 = 5 giây)
            // gp.playSE(2); // Phát âm thanh skill
        }
    }

    public void draw(Graphics2D g2) {
        if (invincible == true) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); 
        }

        BufferedImage image = null;
        if (spriteNum == 1) image = image1;
        if (spriteNum == 2) image = image2;

        // BẮT ĐẦU VẼ TỪ VỊ TRÍ CAMERA (GIỮA MÀN HÌNH) THAY VÌ TỌA ĐỘ X, Y
        int drawX = screenX; 
        int drawY = screenY; 
        int drawWidth = gp.tileSize;
        int drawHeight = gp.tileSize;

        int playerCenterX = screenX + gp.tileSize / 2;
        int playerCenterY = screenY + gp.tileSize / 2;

        // Lật ảnh nếu chuột ở bên trái trung tâm màn hình
        if (mouseH.mouseX < playerCenterX) {
            drawX = screenX + gp.tileSize; 
            drawWidth = -gp.tileSize; 
        }

        if (image != null) {
            g2.drawImage(image, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g2.setColor(Color.WHITE);
            g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize); 
        }

        if (invincible == true) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        // Vẽ tia ngắm từ trung tâm màn hình ra con trỏ chuột
        g2.setColor(Color.RED);
        g2.drawLine(playerCenterX, playerCenterY, mouseH.mouseX, mouseH.mouseY);
    }

    // --- MỚI: LẤY KHUNG VA CHẠM CỦA PLAYER ---
    public Rectangle getBounds() {
        return new Rectangle(x + solidArea.x, y + solidArea.y, solidArea.width, solidArea.height);
    }
}