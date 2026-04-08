import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {
    public boolean spacePressed;
    GamePanel gp; 
    public boolean upPressed, downPressed, leftPressed, rightPressed;

    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_SPACE) {
        spacePressed = true;
        }
        // 1. TRẠNG THÁI MENU
        if (gp.gameState == gp.titleState) {
            if (code == KeyEvent.VK_1 || code == KeyEvent.VK_2) {
                
                // Xác định Class nhân vật
                if (code == KeyEvent.VK_1) gp.player.classType = 0; 
                if (code == KeyEvent.VK_2) gp.player.classType = 1; 

                gp.gameState = gp.playState;
                gp.currentLevel = 1;
                gp.player.setDefaultValues();
                gp.player.hp = gp.player.maxHp;
                gp.particleList.clear(); // Xóa sạch hiệu ứng hạt cũ

                // ==========================================
                // QUAY XỔ SỐ CHỦ ĐỀ MỚI NGAY TỪ MÀN 1
                // ==========================================
                java.util.Random rand = new java.util.Random();
                int randomTheme = rand.nextInt(3); // 0, 1 hoặc 2

                // Dùng hàm trọn gói để set up mọi thứ thay vì gọi lắt nhắt!
                gp.transitionToNewMap(randomTheme, gp.currentLevel); 
                gp.playMusic(0);
            }
        }
        // 2. TRẠNG THÁI ĐANG CHƠI
        else if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_W) upPressed = true;
            if (code == KeyEvent.VK_A) leftPressed = true;
            if (code == KeyEvent.VK_S) downPressed = true;
            if (code == KeyEvent.VK_D) rightPressed = true;
            
            if (code == KeyEvent.VK_P) { 
                gp.gameState = gp.pauseState; // Nhấn P để tạm dừng
            }
        }
        // 3. TRẠNG THÁI TẠM DỪNG
        else if (gp.gameState == gp.pauseState) {
            if (code == KeyEvent.VK_P) {
                gp.gameState = gp.playState; // Nhấn P lần nữa để chơi tiếp
            }
        }
        // 4. TRẠNG THÁI GAME OVER
        else if (gp.gameState == gp.gameOverState) {
            if (code == KeyEvent.VK_R) { 
                
                // Chỉ cần đưa trạng thái về lại Menu
                gp.gameState = gp.titleState;
                
                // Bật lại nhạc Menu (Theo file Sound.java của bạn, ID 6 là menu.wav)
                gp.playMusic(6); 
            }
        }

        // 5. TRẠNG THÁI CHIẾN THẮNG
        else if (gp.gameState == gp.gameWinState) {
            if (code == KeyEvent.VK_ENTER) { 
                // Khi nhấn ENTER, đưa người chơi về lại Màn hình Menu
                gp.gameState = gp.titleState;
                
                // Bật lại nhạc của Menu (Số 4)
                gp.playMusic(4); 
            }
        }
    }
    

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) upPressed = false;
        if (code == KeyEvent.VK_A) leftPressed = false;
        if (code == KeyEvent.VK_S) downPressed = false;
        if (code == KeyEvent.VK_D) rightPressed = false;
        if (code == KeyEvent.VK_SPACE) {
        spacePressed = false;
        }
    }
}