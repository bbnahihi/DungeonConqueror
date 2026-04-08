import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Random;
public class GamePanel extends JPanel implements Runnable {
    
    public final int tileSize = 48; 
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol;  
    public final int screenHeight = tileSize * maxScreenRow; 
    // --- THÊM PHẦN NÀY DƯỚI CÁC THÔNG SỐ MÀN HÌNH ---
    // THÔNG SỐ THẾ GIỚI MỞ
    public final int maxWorldCol = 30; // Bản đồ rộng 50 ô
    public final int maxWorldRow = 30; // Bản đồ cao 50 ô

    // THIẾT LẬP TRẠNG THÁI GAME
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int gameOverState = 3;
    public final int gameWinState = 4;

    Thread gameThread;
    KeyHandler keyH = new KeyHandler(this);
    public MouseHandler mouseH = new MouseHandler(this); 
    
    public Player player = new Player(this, keyH, mouseH);
    public TileManager tileM = new TileManager(this);
    // DANH SÁCH ĐẠN VÀ QUÁI VẬT
    public ArrayList<Bullet> bulletList = new ArrayList<>();
    public ArrayList<Monster> monsterList = new ArrayList<>();
    // QUẢN LÝ BẢN ĐỒ VÀ VA CHẠM
    public CollisionChecker cChecker = new CollisionChecker(this); // THÊM DÒNG NÀY
    public UI ui = new UI(this);
    public int currentLevel = 1;

    // Thêm vào phần khai báo biến
    public ArrayList<Particle> particleList = new ArrayList<>();
    // HỆ THỐNG ÂM THANH
    public Sound music = new Sound();
    public Sound se = new Sound(); // se = Sound Effect
    // Các ID của Hệ Sinh Thái
    public final int THEME_FOREST = 0;
    public final int THEME_DUNGEON = 1;
    public final int THEME_DESERT = 2;
    
    public int currentTheme = THEME_FOREST; // Mặc định là Rừng

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK); 
        this.setDoubleBuffered(true);    
        this.addKeyListener(keyH);
        this.addMouseMotionListener(mouseH);
        this.addMouseListener(mouseH);
        this.setFocusable(true); 

        gameState = titleState;

        playMusic(6);
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start(); 
    }

    @Override
    public void run() {
        while (gameThread != null) {
            update();    
            repaint();   
            try { Thread.sleep(16); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    public void update() {
        // Chỉ cho phép mọi thứ chuyển động khi đang ở trạng thái PLAY
        if (gameState == playState) {
            player.update(); 

            // CẬP NHẬT QUÁI VẬT VÀ VA CHẠM VỚI NGƯỜI
            for (int i = 0; i < monsterList.size(); i++) {
                Monster m = monsterList.get(i);
                m.update();

                if (m.getBounds().intersects(player.getBounds()) && player.invincible == false) {
                    player.hp--; 
                    player.invincible = true; 
                    
                    if (player.hp <= 0) {
                        gameState = gameOverState; // CHẾT THÌ CHUYỂN SANG TRẠNG THÁI GAME OVER
                        stopMusic(); // TẮT NHẠC NỀN
                        playSE(5);   // PHÁT NHẠC GAME OVER (File số 3)
                    }
                }
            }

            // CẬP NHẬT ĐẠN VÀ XÉT VA CHẠM
            for (int i = 0; i < bulletList.size(); i++) {
                Bullet b = bulletList.get(i);
                b.update();

                // Xóa đạn nếu bay ra ngoài màn hình
                // Thay đoạn "b.x > screenWidth..." thành đoạn này:
                if (b.x < 0 || b.x > maxWorldCol * tileSize || b.y < 0 || b.y > maxWorldRow * tileSize) {
                    bulletList.remove(i);
                    i--; 
                    continue; 
                }

                Rectangle bulletHitbox = new Rectangle(b.x, b.y, 10, 10);
                boolean hit = false;

                // NẾU LÀ ĐẠN CỦA NGƯỜI CHƠI -> Bắn quái
                // NẾU LÀ ĐẠN CỦA NGƯỜI CHƠI -> Bắn quái
                if (b.isPlayerBullet == true) {
                    for (int j = 0; j < monsterList.size(); j++) {
                        Monster m = monsterList.get(j);
                        if (bulletHitbox.intersects(m.getBounds())) {
                            
                            m.hp -= b.damage; // ĐÃ SỬA TỪ m.hp-- THÀNH m.hp -= b.damage
                            
                            hit = true; 
                        
                            if (m.hp <= 0) {
                                generateParticles(m.x, m.y);
                                monsterList.remove(j); 
                            }
                            break; 
                        }
                    }
                }
                // NẾU LÀ ĐẠN CỦA QUÁI VẬT -> Bắn người chơi
                else {
                    if (bulletHitbox.intersects(player.getBounds()) && player.invincible == false) {
                        player.hp -= b.damage;
                        player.invincible = true; 
                        hit = true;
                        
                        if (player.hp <= 0) {
                            gameState = gameOverState; 
                            stopMusic(); // TẮT NHẠC NỀN
                            playSE(5);   // PHÁT NHẠC GAME OVER (File số 3)
                        }
                    }
                }

                // Nếu đạn trúng đích (bất kể là trúng ai) thì xóa viên đạn đó
                if (hit == true) {
                    bulletList.remove(i);
                    i--;
                }
   
            }
            // LOGIC SÁT THƯƠNG TỪ DAO CỦA KIẾM SĨ
            if (player.classType == 1 && player.isMeleeAttacking) {
            
            // 1. Dao chém trúng quái
            for (int i = 0; i < monsterList.size(); i++) {
                Monster m = monsterList.get(i);
                if (player.meleeHitbox.intersects(m.getBounds())) {
                    m.hp -= player.meleeDamage; // Trừ tới 3 máu!
                    
                    // Chỉ gây sát thương 1 lần mỗi nhát chém để tránh quái bay hơi ngay lập tức
                    // (Tùy chọn: bạn có thể thêm biến thời gian miễn nhiễm (i-frame) cho quái)
                    
                    if (m.hp <= 0) monsterList.remove(i);
                }
            }
            
            // 2. KIẾM SĨ CẢN ĐẠN CỦA QUÁI
            for (int i = 0; i < bulletList.size(); i++) {
                Bullet b = bulletList.get(i);
                // Giả sử đạn của quái có biến isPlayerBullet = false
                if (!b.isPlayerBullet && player.meleeHitbox.intersects(b.getBounds())) {
                    bulletList.remove(i); // Đạn quái chạm vào kiếm sẽ bị chém đứt!
                }
            }
        }

            // LOGIC CHUYỂN MÀN / CHIẾN THẮNG
            if (monsterList.isEmpty()) {
            // Tọa độ Thế giới của cửa (Phải khớp với tọa độ vẽ ở Bước 2)
            Rectangle doorWorldHitbox = new Rectangle(20 * tileSize, 20 * tileSize, tileSize * 2, tileSize);
            
            // So sánh Hitbox Thế giới của người chơi với Hitbox Thế giới của cửa
            if (player.getBounds().intersects(doorWorldHitbox)) {
                if (currentLevel < 10) { // ĐÃ SỬA THÀNH 10
                    nextLevel();
                } else {
                    gameState = gameWinState; // Giết Boss xong vào cửa là Win!
                    stopMusic();
                    playSE(7);
                }
            }
        }
        }
        for (int i = 0; i < particleList.size(); i++) {
            Particle p = particleList.get(i);
            p.update();
            if (p.life <= 0) {
                particleList.remove(i);
                i--;
            }
        }
        
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // VẼ DỰA TRÊN TRẠNG THÁI HIỆN TẠI
        if (gameState == titleState) {
            ui.drawTitleScreen(g2);
        } else {
            // ĐANG CHƠI THÌ VẼ BẢN ĐỒ, NGƯỜI, QUÁI
            tileM.draw(g2); 
            
           // VẼ CỬA (Chỉ xuất hiện khi hết quái)
        if (monsterList.isEmpty()) {
            // 1. Xác định tọa độ Thế giới của cửa (Ví dụ: ô 20, 20)
            int doorWorldX = 20 * tileSize;
            int doorWorldY = 20 * tileSize;

            // 2. Tính toán tọa độ hiển thị trên Màn hình
            int doorScreenX = doorWorldX - player.x + player.screenX;
            int doorScreenY = doorWorldY - player.y + player.screenY;

            // 3. Vẽ bằng tọa độ Screen
            g2.setColor(Color.CYAN); 
            g2.fillRect(doorScreenX, doorScreenY, tileSize * 2, tileSize);
            
            g2.setColor(Color.WHITE);
            String msg = (currentLevel < 10) ? "CỬA DỊCH CHUYỂN" : "CHIẾN THẮNG";
            g2.drawString(msg, doorScreenX, doorScreenY - 10);
        }

            player.draw(g2); 
        // 4. VẼ HIỆU ỨNG CỦA KIẾM SĨ
        if (player.classType == 1 && player.isMeleeAttacking) {
                
            // KIỂM TRA CHIÊU CUỐI (Giữ nguyên)
            if (player.meleeHitbox.width > tileSize * 2) {
                int screenHitX = player.meleeHitbox.x - player.x + player.screenX;
                int screenHitY = player.meleeHitbox.y - player.y + player.screenY;
                    
                g2.setColor(new Color(255, 215, 0, 150)); 
                g2.fillOval(screenHitX, screenHitY, player.meleeHitbox.width, player.meleeHitbox.height);
                    
                g2.setColor(Color.ORANGE);
                g2.drawOval(screenHitX, screenHitY, player.meleeHitbox.width, player.meleeHitbox.height);
            } 
            // CHÉM THƯỜNG: CHỈ HIỆN LƯỠI KIẾM QUÉT QUA
            else {
                int attackRange = tileSize * 2; 
                int totalConeAngle = 120; // Tổng quãng đường kiếm sẽ quét
                    
                int centerScreenX = player.screenX + 24;
                int centerScreenY = player.screenY + 24;
                int drawX = centerScreenX - attackRange;
                int drawY = centerScreenY - attackRange;

                int centerAngle = (int) Math.toDegrees(-player.meleeAttackAngle);
                int startAngle = centerAngle - totalConeAngle / 2;

                double progress = (double) player.meleeAttackCounter / 15.0;
                int currentSweepAngle = (int) (totalConeAngle * progress);

                // VỊ TRÍ CỦA LƯỠI KIẾM HIỆN TẠI
                int bladeThickness = 20; // Độ dày của lưỡi kiếm (20 độ)
                int bladeStartAngle = startAngle + currentSweepAngle - bladeThickness;
                    
                // LỚP 1: Viền ngoài của lưỡi kiếm (Màu xanh lơ chớp nhoáng)
                g2.setColor(new Color(150, 255, 255, 220)); 
                g2.fillArc(drawX, drawY, attackRange * 2, attackRange * 2, bladeStartAngle, bladeThickness);

                // LỚP 2: Lõi kim loại của kiếm (Màu trắng tinh)
                // Vẽ lùi vào trong một chút (drawX+5) để tạo độ sắc của mép kiếm
                g2.setColor(Color.WHITE); 
                g2.fillArc(drawX + 5, drawY + 5, (attackRange * 2) - 10, (attackRange * 2) - 10, bladeStartAngle, bladeThickness);
            }
        }

            for (int i = 0; i < monsterList.size(); i++) {
                monsterList.get(i).draw(g2);
            }

            for (int i = 0; i < bulletList.size(); i++) {
                bulletList.get(i).draw(g2);
            }

            ui.draw(g2);

            // NẾU TẠM DỪNG HOẶC CHẾT, VẼ MỘT LỚP PHỦ ĐEN LÊN TRÊN CÙNG
            if (gameState == pauseState) {
                ui.drawPauseScreen(g2);
            }
            if (gameState == gameOverState) {
                ui.drawGameOverScreen(g2);
            }
            else if (gameState == gameWinState) {
            ui.drawGameWinScreen(g2);
            }
            for (int i = 0; i < particleList.size(); i++) {
                particleList.get(i).draw(g2);
                }   
        }
    
        g2.dispose(); 
    }
    public void spawnMonsters(int level) {
        // ==========================================
        // NẾU LÀ MÀN 10: CHỈ SINH RA TRÙM CUỐI
        // ==========================================
        if (level == 10) {
            // Sinh Boss ở tọa độ chính giữa nửa trên bản đồ
            int bossWorldX = (maxWorldCol / 2) * tileSize;
            int bossWorldY = (maxWorldRow / 4) * tileSize;
            
            Monster boss = new Monster(this, bossWorldX, bossWorldY, 3);
            monsterList.add(boss);
            return; // Dừng hàm tại đây, KHÔNG sinh bầy quái nhỏ nữa!
        }
        // TĂNG SỐ LƯỢNG THEO LEVEL
        int monsterCount = 5 + (level * 3); 
        int spawned = 0;
        
        while (spawned < monsterCount) {
            int col = (int)(Math.random() * (maxWorldCol - 2)) + 1;
            int row = (int)(Math.random() * (maxWorldRow - 2)) + 1;

            if (tileM.mapTileNum[col][row] == 0) {
                int distance = Math.abs(col - 15) + Math.abs(row - 15);
                
                if (distance > 8) { 
                    int worldX = col * tileSize;
                    int worldY = row * tileSize;
                    
                    int type = (Math.random() < 0.6) ? 1 : 2; 
                    
                    // Khởi tạo quái vật với HP và tốc độ GỐC
                    Monster m = new Monster(this, worldX, worldY, type);
                    
                    // ==========================================
                    // ĐÃ XÓA TĂNG CHỈ SỐ THEO LEVEL
                    // Chỉ giữ lại một chút đặc trưng nhẹ của map (Cố định, không mạnh lên)
                    // ==========================================
                    if (currentTheme == THEME_DUNGEON) {
                        m.hp += 1; // Hầm ngục: Quái trâu hơn 1 chút thôi
                    } 
                    else if (currentTheme == THEME_DESERT) {
                        m.speed += 1; // Sa mạc: Quái chạy nhanh hơn 1 chút
                    }
                    // Nếu ở Rừng (THEME_FOREST), quái giữ nguyên gốc 100%
                    
                    monsterList.add(m);
                    spawned++; 
                }
            }
        }
    }

    public void nextLevel() {
    // 1. Tăng cấp độ
    currentLevel++;

    // 2. Chọn chủ đề ngẫu nhiên (0: Forest, 1: Dungeon, 2: Desert)
    // Đảm bảo chủ đề mới khác hoàn toàn chủ đề hiện tại
    int nextTheme;
    java.util.Random rand = new java.util.Random();
    do {
        nextTheme = rand.nextInt(3); 
    } while (nextTheme == currentTheme);

    // 3. Thực hiện chuyển đổi map
    transitionToNewMap(nextTheme, currentLevel);
}
    public void playMusic(int i) {
        music.stop();
        music.setFile(i);
        music.play();
        music.loop(); // Nhạc nền thì phải lặp lại
    }

    public void stopMusic() {
        music.stop();
    }

    public void playSE(int i) {
        se.setFile(i); // Nạp file âm thanh vào trước
        
        // --- CHỈNH ÂM LƯỢNG TÙY THEO LOẠI ÂM THANH ---
        if (i == 1) { 
            // Nếu là file số 1 (Tiếng súng), giảm đi 15 decibel
            se.setVolume(-15.0f); 
        } else if (i == 0) {
            // Nếu sau này bạn có muốn giảm âm lượng nhạc nền (music), bạn có thể làm tương tự ở hàm playMusic
        } else {
            // Các tiếng khác (Quái chết, Game over) giữ nguyên âm lượng gốc
            se.setVolume(0.0f); 
        }
        
        se.play(); // Cuối cùng mới phát âm thanh
    }
    // ==========================================
    // HÀM TẠO HIỆU ỨNG HẠT (DÙNG CHUNG CHO CẢ SÚNG VÀ DAO)
    // ==========================================
    public void generateParticles(int worldX, int worldY) {
        // Tạo 20 hạt khi quái chết
        for (int k = 0; k < 20; k++) {
            // Tốc độ và hướng ngẫu nhiên
            double xVel = (Math.random() - 0.5) * 6; // Bay trái/phải
            double yVel = (Math.random() - 0.5) * 6; // Bay lên/xuống
            
            // Sinh hạt tại tâm con quái, màu đỏ, size 6, sống 40 khung hình
            Particle p = new Particle(this, worldX + tileSize/2, worldY + tileSize/2, Color.RED, 6, xVel, yVel, 40);
            particleList.add(p);
        }
    }
// Hàm này được gọi khi nhân vật đi vào Cổng Dịch Chuyển hoặc qua Ải
    // 1. ĐÃ SỬA CỬA NGÕ: Nhận vào int targetTheme và int level
    public void transitionToNewMap(int targetTheme, int level) {
        
        // Dọn dẹp chiến trường cũ
        bulletList.clear(); 
        monsterList.clear(); 

        // CẬP NHẬT ĐỒ HỌA MỚI
        currentTheme = targetTheme;
        tileM.getTileInfo(); 
        
        // 2. LÚC NÀY MÁY TÍNH ĐÃ HIỂU 'level' LÀ GÌ NÊN SẼ HẾT LỖI
        tileM.loadMap(level); 

        //  HỒI MÁU KHI QUA MÀN 
        player.hp += 2;
        if (player.hp > player.maxHp) {
            player.hp = player.maxHp;
        }
        // Reset nhân vật về điểm xuất phát (Ví dụ: ô 15x15)
        player.x = tileSize * 15; 
        player.y = tileSize * 15;
        player.isMeleeAttacking = false; 
        spawnMonsters(level);
    }
    
}