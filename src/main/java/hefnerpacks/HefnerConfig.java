package hefnerpacks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class HefnerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("hefner_packs.json").toFile();

    public static HefnerConfig INSTANCE = new HefnerConfig();

    public int opacity = 80;            // Прозрачность интерфейса (20..100%)
    public int menuScale = 100;         // Размер меню (60..140%)
    public boolean glowEnabled = true;  // Свечение
    public int snowIntensity = 100;     // Интенсивность снегопада (0..100%)
    public Theme theme = Theme.PURPLE;  // PURPLE, BLUE, RED, WHITE
    public int cornerRadius = 12;       // Скругление рамок (0..24px)

    public enum Theme {
        PURPLE("Фиолетовая", 0xFF9B4DFF, 0xFF4C1D95, 0xFF1A0F2E),
        BLUE("Синяя",        0xFF3B82F6, 0xFF1E3A8A, 0xFF0E1A33),
        RED("Красная",       0xFFEF4444, 0xFF7F1D1D, 0xFF2A1014),
        WHITE("Белая",       0xFFF1F5F9, 0xFF64748B, 0xFF1C2029);

        public final String label;
        public final int accent;
        public final int secondary;
        public final int bg;

        Theme(String label, int accent, int secondary, int bg) {
            this.label = label;
            this.accent = accent;
            this.secondary = secondary;
            this.bg = bg;
        }

        public Theme next() {
            Theme[] v = values();
            return v[(ordinal() + 1) % v.length];
        }

        public Theme prev() {
            Theme[] v = values();
            return v[(ordinal() - 1 + v.length) % v.length];
        }
    }

    public void resetAll() {
        opacity = 80;
        menuScale = 100;
        glowEnabled = true;
        snowIntensity = 100;
        theme = Theme.PURPLE;
        cornerRadius = 12;
    }

    public void resetAppearance() {
        opacity = 80;
        menuScale = 100;
        glowEnabled = true;
        theme = Theme.PURPLE;
        cornerRadius = 12;
    }

    public static void load() {
        if (!FILE.exists()) {
            save();
            return;
        }
        try (FileReader r = new FileReader(FILE)) {
            HefnerConfig loaded = GSON.fromJson(r, HefnerConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        try (FileWriter w = new FileWriter(FILE)) {
            GSON.toJson(INSTANCE, w);
        } catch (IOException ignored) {
        }
    }
}
