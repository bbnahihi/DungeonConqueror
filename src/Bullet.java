import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Bullet extends Entity {
    
    double dx, dy; 
    GamePanel gp;
    public boolean isPlayerBullet; 
    public int damage; // Thêm biến sát thương

    // ĐÃ SỬA: Thêm tham số 'int damage' vào cuối hàm
    public Bullet(GamePanel gp, int startX, int startY, int targetX, int targetY, boolean isPlayerBullet, int damage) {
        this.gp = gp;
        this.x = startX;
        this.y = startY;
        this.speed = 10; 
        this.isPlayerBullet = isPlayerBullet; 
        this.damage = damage; // Lưu sát thương của viên đạn này lại

        double angle = Math.atan2(targetY - startY, targetX - startX);
        dx = speed * Math.cos(angle);
        dy = speed * Math.sin(angle);
    }

    public void update() {
        x += (int) dx;
        y += (int) dy;
    }

    public void draw(Graphics2D g2) {
        // CÔNG THỨC CUỘN CAMERA
        int screenX = x - gp.player.x + gp.player.screenX;
        int screenY = y - gp.player.y + gp.player.screenY;

        if (isPlayerBullet) {
            g2.setColor(Color.YELLOW);
        } else {
            g2.setColor(Color.MAGENTA);
        }
        
        g2.fillOval(screenX, screenY, 10, 10);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 16, 16); 
    }
}