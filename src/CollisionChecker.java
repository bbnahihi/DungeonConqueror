import java.awt.Rectangle;

public class CollisionChecker {
    
    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Player player) {
        
        // 1. Tìm tọa độ 4 cạnh của vùng va chạm (Hitbox) của nhân vật trong thế giới thật
        int entityLeftWorldX = player.x + player.solidArea.x;
        int entityRightWorldX = player.x + player.solidArea.x + player.solidArea.width;
        int entityTopWorldY = player.y + player.solidArea.y;
        int entityBottomWorldY = player.y + player.solidArea.y + player.solidArea.height;

        // 2. Quy đổi tọa độ Pixel sang tọa độ Ô (Cột và Hàng trên lưới bản đồ)
        int entityLeftCol = entityLeftWorldX / gp.tileSize;
        int entityRightCol = entityRightWorldX / gp.tileSize;
        int entityTopRow = entityTopWorldY / gp.tileSize;
        int entityBottomRow = entityBottomWorldY / gp.tileSize;

        // 3. Khóa giới hạn (Tránh lỗi văng game khi đi ra quá rìa bản đồ)
        if (entityLeftCol < 0) entityLeftCol = 0;
        if (entityRightCol >= gp.maxWorldCol) entityRightCol = gp.maxWorldCol - 1;
        if (entityTopRow < 0) entityTopRow = 0;
        if (entityBottomRow >= gp.maxWorldRow) entityBottomRow = gp.maxWorldRow - 1;

        // 4. Kiểm tra xem 4 góc của nhân vật đang giẫm lên ô đất số mấy
        int tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];    // Góc Trái - Trên
        int tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];   // Góc Phải - Trên
        int tileNum3 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow]; // Góc Trái - Dưới
        int tileNum4 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];// Góc Phải - Dưới

        // 5. Nếu bất kỳ góc nào chạm vào ô số 1 (Tường / Chướng ngại vật)
        if (tileNum1 == 1 || tileNum2 == 1 || tileNum3 == 1 || tileNum4 == 1) {
            // Bật công tắc va chạm lên!
            player.collisionOn = true; 
        }
    }

    public boolean checkWallCollision(int targetX, int targetY, Rectangle hitbox) {
        
        int leftX = targetX + hitbox.x;
        int rightX = targetX + hitbox.x + hitbox.width;
        int topY = targetY + hitbox.y;
        int bottomY = targetY + hitbox.y + hitbox.height;

        int leftCol = leftX / gp.tileSize;
        int rightCol = rightX / gp.tileSize;
        int topRow = topY / gp.tileSize;
        int bottomRow = bottomY / gp.tileSize;

        // --- SỬA LỖI TẠI ĐÂY ---
        // Đổi gp.maxScreenCol thành gp.maxWorldCol
        // Đổi gp.maxScreenRow thành gp.maxWorldRow
        if (leftCol < 0 || rightCol >= gp.maxWorldCol || topRow < 0 || bottomRow >= gp.maxWorldRow) {
            return true; // Coi ngoài mép bản đồ cũng là bức tường không thể đi qua
        }

        int tileTopLeft = gp.tileM.mapTileNum[leftCol][topRow];
        int tileTopRight = gp.tileM.mapTileNum[rightCol][topRow];
        int tileBottomLeft = gp.tileM.mapTileNum[leftCol][bottomRow];
        int tileBottomRight = gp.tileM.mapTileNum[rightCol][bottomRow];

        if (gp.tileM.tile[tileTopLeft].collision == true || 
            gp.tileM.tile[tileTopRight].collision == true || 
            gp.tileM.tile[tileBottomLeft].collision == true || 
            gp.tileM.tile[tileBottomRight].collision == true) {
            return true; 
        }

        return false; 
    }
}