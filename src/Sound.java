import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class Sound {

    // LƯU TRỮ ĐƯỜNG DẪN FILE (Như cũ)
    URL soundURL[] = new URL[30];
    
    // MỚI: MẢNG LƯU TRỮ CÁC TRÌNH PHÁT NHẠC ĐÃ ĐƯỢC NẠP SẴN VÀO RAM
    Clip[] clipArray = new Clip[30];
    int currentSoundId;

    public Sound() {
        // Hãy đổi tên file .wav dưới đây cho khớp với tên file thật của bạn nhé!
        
        soundURL[0] = getClass().getResource("/res/music.wav");       // Nhạc nền
        
        // --- ÂM THANH SÚNG ---
        soundURL[1] = getClass().getResource("/res/gun_shoot.wav");   // ID 1: Bắn thường
        soundURL[3] = getClass().getResource("/res/gun_ulti.wav");    // ID 3: Chiêu cuối súng (VD: Tiếng súng máy/laze)
        
        // --- ÂM THANH ĐAO KIẾM ---
        soundURL[2] = getClass().getResource("/res/sword_swing.wav"); // ID 2: Chém thường
        soundURL[4] = getClass().getResource("/res/sword_ulti.wav");  // ID 4: Chiêu cuối dao (VD: Tiếng nổ/bão kiếm)
        
        soundURL[5] = getClass().getResource("/res/gameover.wav");
        soundURL[6] = getClass().getResource("/res/menu.wav");
        soundURL[7] = getClass().getResource("/res/win.wav");
        
        // Vòng lặp nạp RAM (Giữ nguyên như cũ)
        for(int i = 0; i < soundURL.length; i++) {
            if(soundURL[i] != null) {
                try {
                    AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
                    clipArray[i] = AudioSystem.getClip();
                    clipArray[i].open(ais);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void setFile(int i) {
        // Thay vì mở file mới, bây giờ ta chỉ cần "Chỉ điểm" ID của âm thanh cần phát
        currentSoundId = i;
    }

    public void play() {
        if(clipArray[currentSoundId] != null) {
            // TUA LẠI TỪ ĐẦU (Rewind) và PHÁT (Start)
            // Lệnh này không tốn thời gian truy cập ổ cứng nên game sẽ KHÔNG BỊ KHỰNG
            clipArray[currentSoundId].setFramePosition(0);
            clipArray[currentSoundId].start();
        }
    }

    public void loop() {
        if(clipArray[currentSoundId] != null) {
            clipArray[currentSoundId].loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void stop() {
        if(clipArray[currentSoundId] != null) {
            clipArray[currentSoundId].stop();
        }
    }

    public void setVolume(float volume) {
        if(clipArray[currentSoundId] != null) {
            FloatControl gainControl = (FloatControl) clipArray[currentSoundId].getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(volume);
        }
    }
}