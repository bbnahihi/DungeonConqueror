import java.awt.Graphics2D;
import javax.imageio.ImageIO;

public class TileManager {
    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        this.gp = gp;
        tile = new Tile[10]; 
        
        // MẢNG HIỆN TẠI LÀ 50x50
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];
        
        getTileInfo(); // Bây giờ hàm này sẽ tự động đọc biến gp.currentTheme để lấy ảnh
        loadMap(1);
    }

    // ==========================================
    // ĐÃ NÂNG CẤP: TỰ ĐỘNG NẠP ẢNH THEO CHỦ ĐỀ
    // ==========================================
    public void getTileInfo() {
        // 1. Dựa vào biến currentTheme bên GamePanel để quyết định đường dẫn thư mục
        String themePath = "";
        
        // Đảm bảo bên GamePanel.java bạn ĐÃ KHAI BÁO biến: public int currentTheme = 0;
        if (gp.currentTheme == 0) {
            themePath = "/res/tiles/forest/";
        } else if (gp.currentTheme == 1) {
            themePath = "/res/tiles/dungeon/";
        } else if (gp.currentTheme == 2) {
            themePath = "/res/tiles/desert/";
        } else {
            themePath = "/res/tiles/forest/"; // Phòng hờ lỗi, mặc định là Rừng
        }

        try {
            // 2. Nạp ảnh từ thư mục vừa chọn (Đảm bảo tên file phải là floor.png và wall.png ở mọi thư mục)
            tile[0] = new Tile();
            tile[0].image = ImageIO.read(getClass().getResourceAsStream(themePath + "floor.png"));
            tile[0].collision = false;

            tile[1] = new Tile();
            tile[1].image = ImageIO.read(getClass().getResourceAsStream(themePath + "wall.png"));
            tile[1].collision = true; 
            
            // Tương lai nếu có tile[2] (Nước, dung nham) thì bạn thêm tiếp vào đây
            
        } catch (Exception e) {
            System.out.println("Lỗi nạp ảnh map từ thư mục: " + themePath);
            e.printStackTrace();
        }
    }

    // ==========================================
    // LOGIC TẠO MAP VÀ VẼ MAP GIỮ NGUYÊN 100%
    // ==========================================
    public void loadMap(int level) {
        // Tự động sinh bản đồ

        if (level == 10) {
            for(int row = 0; row < gp.maxWorldRow; row++) {
                for(int col = 0; col < gp.maxWorldCol; col++) {
                    // Chỉ giữ lại viền tường bao quanh bản đồ
                    if (row == 0 || row == gp.maxWorldRow - 1 || col == 0 || col == gp.maxWorldCol - 1) {
                        mapTileNum[col][row] = 1; 
                    } else {
                        mapTileNum[col][row] = 0; // Trống trơn hoàn toàn ở giữa!
                    }
                }
            }
            return; // Thoát hàm luôn, không chạy các lệnh sinh map ngẫu nhiên bên dưới nữa
        }
        for(int row = 0; row < gp.maxWorldRow; row++) {
            for(int col = 0; col < gp.maxWorldCol; col++) {
                
                // Tạo viền tường bao quanh
                if (row == 0 || row == gp.maxWorldRow - 1 || col == 0 || col == gp.maxWorldCol - 1) {
                    mapTileNum[col][row] = 1; 
                } else {
                    // Tỉ lệ 10% xuất hiện chướng ngại vật ngẫu nhiên
                    if (Math.random() < 0.1) {
                        mapTileNum[col][row] = 1; 
                    } else {
                        mapTileNum[col][row] = 0; // Đất trống
                    }
                }
            }
        }
        
        // Tạo "Vùng an toàn" 3x3 ở chính giữa bản đồ
        for(int i = 14; i <= 16; i++) {
            for(int j = 14; j <= 16; j++) {
                mapTileNum[i][j] = 0; 
            }
        }

        // ==========================================
        // 2. MỚI: TẠO VÙNG AN TOÀN CHO CỔNG DỊCH CHUYỂN
        // ==========================================
        // Cửa đang nằm ở ô (20, 20) và rộng 2 ô (20 và 21). 
        // Chúng ta sẽ "ủi phẳng" một khu vực 4x3 xung quanh cửa thành đất trống (số 0)
        for (int col = 19; col <= 22; col++) {
            for (int row = 19; row <= 21; row++) {
                // Đảm bảo không quét nhầm ra ngoài rìa bản đồ
                if (col < gp.maxWorldCol && row < gp.maxWorldRow) {
                    mapTileNum[col][row] = 0; 
                }
            }
        }
    }

    public void draw(Graphics2D g2) {
        // --- THUẬT TOÁN CAMERA ---
        for (int row = 0; row < gp.maxWorldRow; row++) {
            for (int col = 0; col < gp.maxWorldCol; col++) {
                
                int tileNum = mapTileNum[col][row]; 
                
                int worldX = col * gp.tileSize;
                int worldY = row * gp.tileSize;

                int screenX = worldX - gp.player.x + gp.player.screenX;
                int screenY = worldY - gp.player.y + gp.player.screenY;

                // TỐI ƯU HIỆU NĂNG
                if (worldX + gp.tileSize > gp.player.x - gp.player.screenX &&
                    worldX - gp.tileSize < gp.player.x + gp.player.screenX &&
                    worldY + gp.tileSize > gp.player.y - gp.player.screenY &&
                    worldY - gp.tileSize < gp.player.y + gp.player.screenY) {
                    
                    if (tile[tileNum].image != null) {
                        g2.drawImage(tile[tileNum].image, screenX, screenY, gp.tileSize, gp.tileSize, null);
                    }
                }
            }
        }
    }
}