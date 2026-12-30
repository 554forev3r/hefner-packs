package texmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Меню Hefner packs в стиле референсов (каталог паков + настройки), 1320x730. */
public class MenuScreen extends Screen {
    private static final String[] TABS = {"Меч", "Булава", "Тотем", "Яблоко", "Броня", "Небо", "Настройки"};
    private static final int[][] TAB_SLOTS = {{0, 1}, {2}, {3}, {4}, {5, 6}, {7}, {}};
    private static final int[] THEMES = {0x8B2CF5, 0x2F8FE8, 0xE8344E, 0x25B57A};
    private static final String[] THEME_NAMES = {"Фиолетовая", "Синяя", "Красная", "Зелёная"};
    private static final String[] KEYS = {"opacity", "size", "snow", "radius", "glow", "theme"};
    private static final int[] DEFAULTS = {80, 100, 100, 12, 1, 0};
    private static final int[][] RANGE = {{40, 100}, {75, 110}, {0, 100}, {0, 24}};
    private static final String[] LABELS = {
        "Прозрачность интерфейса",
        "Размер меню",
        "Интенсивность снегопада",
        "Скругление рамок"
    };
    private static final String[] FONT = Skins.text("/font.txt").split("\n");
    private static final String[] WIDTHS = FONT[1].split(",");

    private static int tab = 0;
    private boolean changed = false;
    private boolean showInfo = false;
    private String statusBanner = null;
    private long statusUntil = 0L;
    private float s, ox, oy;

    public MenuScreen() {
        super(Component.literal("Hefner packs"));
    }

    private static int get(int i) {
        return Skins.setting(KEYS[i], DEFAULTS[i]);
    }

    private int accent() {
        return 0xFF000000 | THEMES[Math.floorMod(get(5), THEMES.length)];
    }

    private int accentSoft(int alpha) {
        return (alpha << 24) | (accent() & 0x00FFFFFF);
    }

    private void layout() {
        s = Math.min(width * 0.94f / 1320f, height * 0.94f / 730f) * (get(1) / 100f);
        ox = (width - 1320f * s) / 2f;
        oy = (height - 730f * s) / 2f;
    }

    private static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5));
            g.fill(x + in, y + i, x + w - in, y + i + 1, color);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int r, int bg, int border, boolean glow) {
        if (glow && get(4) == 1) {
            for (int i = 8; i > 0; i -= 2) {
                round(g, x - i, y - i, w + i * 2, h + i * 2, r + i, accentSoft(14));
            }
        }
        round(g, x, y, w, h, r, border);
        round(g, x + 2, y + 2, Math.max(0, w - 4), Math.max(0, h - 4), Math.max(0, r - 2), bg);
    }

    private void card(GuiGraphics g, int x, int y, int w, int h, boolean active, boolean hovered) {
        int r = get(3);
        if (active && get(4) == 1) {
            for (int i = 6; i > 0; i -= 2) {
                round(g, x - i, y - i, w + i * 2, h + i * 2, r + i, accentSoft(28));
            }
        }
        int border = active ? accent() : (hovered ? accentSoft(190) : 0xFF3E2D6B);
        int bg = active ? (0xFF281548 | accentSoft(75)) : (hovered ? 0xFF1D1236 : 0xFF130B24);
        round(g, x, y, w, h, r, border);
        round(g, x + 2, y + 2, Math.max(0, w - 4), Math.max(0, h - 4), Math.max(0, r - 2), bg);
    }

    private static int length(String text, int size) {
        int total = 0;
        for (char c : text.toCharArray()) {
            int i = FONT[0].indexOf(c);
            if (i >= 0) total += Integer.parseInt(WIDTHS[i].trim());
        }
        return total * size / 30;
    }

    private void text(GuiGraphics g, String text, int x, int y, int size, int color) {
        Identifier id = Identifier.fromNamespaceAndPath("texturemenu", "textures/gui/font.png");
        int atlas = Integer.parseInt(FONT[2].trim());
        int cell = size * 4 / 3;
        for (char c : text.toCharArray()) {
            int i = FONT[0].indexOf(c);
            if (i < 0) continue;
            g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, i % 16 * 40, i / 16 * 40, cell, cell, 40, 40, 640, atlas, color);
            x += Integer.parseInt(WIDTHS[i].trim()) * size / 30;
        }
    }

    private void centered(GuiGraphics g, String text, int x, int y, int size, int color) {
        text(g, text, x - length(text, size) / 2, y, size, color);
    }

    private void centered(GuiGraphics g, String text, int x, int y, int size) {
        centered(g, text, x, y, size, 0xFFFFFFFF);
    }

    private static void image(GuiGraphics g, String name, int x, int y, int w, int h) {
        Identifier id = Identifier.fromNamespaceAndPath("texturemenu", "textures/gui/" + name);
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, w, h, w, h, w, h);
    }

    private static int tileX(int i) {
        return 292 + (i % 6) * 134;
    }

    private int tileY(int row, int i) {
        return 178 + row * 252 + (i / 6) * 112;
    }

    private void flashStatus(String msg) {
        statusBanner = msg;
        statusUntil = System.currentTimeMillis() + 2400L;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x88090514);
        layout();
        double mx = (mouseX - ox) / s;
        double my = (mouseY - oy) / s;

        g.pose().pushMatrix();
        g.pose().translate(ox, oy);
        g.pose().scale(s, s);

        int alpha = get(0) * 255 / 100;
        int r = get(3);
        panel(g, -4, -4, 1328, 738, r + 14, (alpha << 24) | 0x110A22, accent(), true);

        // Левая панель категорий
        round(g, 14, 14, 244, 678, Math.max(8, r + 4), 0x660B0617);
        ItemStack[] icons = {
            new ItemStack(Items.DIAMOND_SWORD),
            new ItemStack(Items.MACE),
            new ItemStack(Items.TOTEM_OF_UNDYING),
            new ItemStack(Items.GOLDEN_APPLE),
            new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.SNOWBALL),
            new ItemStack(Items.COMPARATOR)
        };
        for (int i = 0; i < TABS.length; i++) {
            int ty = 22 + i * 66;
            boolean active = tab == i;
            boolean hover = in(mx, my, 22, ty, 228, 60);
            if (active || hover) {
                card(g, 22, ty, 228, 60, active, hover);
            }
            g.pose().pushMatrix();
            g.pose().translate(36, ty + 6);
            g.pose().scale(3f, 3f);
            g.renderItem(icons[i], 0, 0);
            g.pose().popMatrix();
            text(g, TABS[i], 104, ty + 16, 23, active ? 0xFFFFFFFF : 0xFFD9CFFF);
        }

        // Шапка и быстрые иконки справа (палитра, шестерёнка, инфо, закрыть)
        text(g, "Hefner packs", 292, 18, 46, accent());
        String subtitle = tab == 6
            ? "Настройки"
            : "Welcome " + minecraft.getUser().getName() + " - owner";
        text(g, subtitle, 292, 78, 21, 0xFFE8E0FF);

        drawTopIcon(g, 1084, 24, "palette", false, in(mx, my, 1084, 24, 42, 42));
        drawTopIcon(g, 1136, 24, "gear", tab == 6, in(mx, my, 1136, 24, 42, 42));
        drawTopIcon(g, 1188, 24, "info", showInfo, in(mx, my, 1188, 24, 42, 42));
        drawTopIcon(g, 1244, 24, "close", false, in(mx, my, 1244, 24, 42, 42));

        if (tab == 6) {
            settings(g, mx, my);
        } else {
            catalog(g, mx, my);
        }

        if (statusBanner != null && System.currentTimeMillis() < statusUntil) {
            panel(g, 292, 602, 760, 42, 10, 0xEE1D1038, accent(), false);
            centered(g, statusBanner, 672, 612, 19, 0xFFF4EEFF);
        }

        if (showInfo) {
            panel(g, 430, 175, 520, 250, 14, 0xF5140B26, accent(), true);
            centered(g, "Информация о версии v1.0", 690, 202, 26, accent());
            centered(g, "Hefner packs — Fabric 1.21.11", 690, 250, 20, 0xFFFFFFFF);
            centered(g, "Профилей/вариантов загружено в каталоге", 690, 286, 18, 0xFFD9CFFF);
            centered(g, "Made with love by sosonut554", 690, 324, 20, 0xFFC59BFF);
            card(g, 615, 364, 150, 42, true, in(mx, my, 615, 364, 150, 42));
            centered(g, "Закрыть", 690, 375, 20);
        }

        // Зимний декор снизу
        for (int i = 0; i < 40; i++) {
            int h = 24 + (i * 7 % 3) * 4;
            round(g, i * 34 - 10, 734 - h, 48, h, 14, 0xFFD9D4F5);
        }
        image(g, "tree.png", 8, 482, 244, 236);
        image(g, "snowman.png", 1234, 626, 80, 95);

        // Снегопад
        long time = System.currentTimeMillis();
        int flakes = get(2) * 70 / 100;
        for (int i = 0; i < flakes; i++) {
            int speed = 25 + (i * 13 % 40);
            int y = (int) ((time * speed / 1000L + i * 97L) % 710L);
            int x = 20 + (i * 191 % 1270) + (int) (Math.sin(time / 700.0 + i) * 12.0);
            int size = 2 + (i % 3);
            g.fill(x - size, y, x + size + 1, y + 1, 0x99CFC4FF);
            g.fill(x, y - size, x + 1, y + size + 1, 0x99CFC4FF);
        }

        g.pose().popMatrix();
    }

    private void drawTopIcon(GuiGraphics g, int x, int y, String kind, boolean active, boolean hover) {
        int r = Math.min(10, get(3));
        round(g, x, y, 42, 42, r, active ? accent() : (hover ? 0xFF2D1A54 : 0xFF190E30));
        int c = active || hover ? 0xFFFFFFFF : 0xFFD6C8FF;
        switch (kind) {
            case "palette" -> {
                g.fill(x + 12, y + 12, x + 19, y + 19, 0xFFFF6B9D);
                g.fill(x + 23, y + 12, x + 30, y + 19, 0xFF66D9FF);
                g.fill(x + 12, y + 23, x + 19, y + 30, 0xFFFFD166);
                g.fill(x + 23, y + 23, x + 30, y + 30, accent());
            }
            case "gear" -> {
                g.fill(x + 18, y + 8, x + 24, y + 34, c);
                g.fill(x + 8, y + 18, x + 34, y + 24, c);
                round(g, x + 13, y + 13, 16, 16, 8, active ? accent() : 0xFF190E30);
            }
            case "info" -> centered(g, "i", x + 21, y + 10, 24, c);
            case "close" -> centered(g, "X", x + 21, y + 11, 22, c);
        }
    }

    private void catalog(GuiGraphics g, double mx, double my) {
        int[] slots = TAB_SLOTS[tab];
        for (int row = 0; row < slots.length; row++) {
            int slot = slots[row];
            String head = slots.length == 1 ? TABS[tab] : (row == 0 ? "Алмазные" : "Незеритовые");
            text(g, head, 292, 134 + row * 252, 24, accent());
            for (int i = 0; i < Skins.count(slot); i++) {
                int x = tileX(i);
                int y = tileY(row, i);
                boolean selected = Skins.chosen(slot) == i;
                boolean hover = in(mx, my, x, y, 122, 104);
                card(g, x, y, 122, 104, selected, hover);
                Identifier id = Identifier.fromNamespaceAndPath("texturemenu", "textures/gui/skins/" + slot + "_" + i + ".png");
                g.blit(RenderPipelines.GUI_TEXTURED, id, x + 29, y + 8, 0, 0, 64, 64, 32, 32, 32, 32);
                centered(g, Skins.name(slot, i), x + 61, y + 74, 18);
            }
        }
        if (tab == 5 && !net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("nuit")) {
            text(g, "Нет мода Nuit: небо не будет работать", 292, 310, 22, 0xFFFF6666);
        }

        // Правый промо-блок
        panel(g, 1078, 134, 212, 430, Math.max(10, get(3)), 0x88140B29, 0xFF3E2D6B, false);
        image(g, "logo.png", 1122, 168, 125, 107);
        centered(g, "Hefner packs", 1184, 296, 22, accent());
        centered(g, "Лучшие паки", 1184, 344, 17, 0xFFE8E0FF);
        centered(g, "для твоего комфорта!", 1184, 370, 17, 0xFFE8E0FF);
        centered(g, "Made with love", 1184, 466, 17, 0xFFC59BFF);
        centered(g, "by sosonut554", 1184, 492, 17, 0xFFC59BFF);

        // Нижние кнопки каталога
        card(g, 790, 660, 200, 54, false, in(mx, my, 790, 660, 200, 54));
        centered(g, "Обычная", 890, 674, 24);
        card(g, 1010, 660, 200, 54, true, in(mx, my, 1010, 660, 200, 54));
        centered(g, "Готово", 1110, 674, 24);
    }

    private void settings(GuiGraphics g, double mx, double my) {
        // Блок 1: Основные настройки
        panel(g, 292, 124, 998, 296, 12, 0x88140B29, 0xFF3E2D6B, false);
        text(g, "Основные настройки", 316, 138, 22, accent());

        for (int i = 0; i < 4; i++) {
            int y = 172 + i * 58;
            text(g, LABELS[i], 316, y + 12, 20, 0xFFFFFFFF);
            int v = get(i);
            int fill = 360 * (v - RANGE[i][0]) / (RANGE[i][1] - RANGE[i][0]);
            round(g, 710, y + 20, 360, 8, 4, 0xFF2A2048);
            round(g, 710, y + 20, Math.max(8, fill), 8, 4, accent());
            round(g, 698 + fill, y + 12, 24, 24, 12, accent());
            text(g, v + (i == 3 ? "px" : "%"), 1094, y + 12, 20, 0xFFFFFFFF);
        }

        // Блок 2: Внешний вид
        panel(g, 292, 434, 998, 114, 12, 0x88140B29, 0xFF3E2D6B, false);
        text(g, "Внешний вид", 316, 448, 22, accent());

        boolean glowOn = get(4) == 1;
        card(g, 316, 484, 464, 48, glowOn, in(mx, my, 316, 484, 464, 48));
        centered(g, "Свечение: " + (glowOn ? "ВКЛ" : "ВЫКЛ"), 548, 497, 20);

        String themeLabel = THEME_NAMES[Math.floorMod(get(5), THEME_NAMES.length)];
        card(g, 804, 484, 464, 48, false, in(mx, my, 804, 484, 464, 48));
        centered(g, "Цветовая тема: " + themeLabel, 1036, 497, 20);

        // Блок 3: Дополнительно
        panel(g, 292, 562, 998, 122, 12, 0x88140B29, 0xFF3E2D6B, false);
        text(g, "Дополнительно", 316, 574, 20, accent());

        card(g, 316, 604, 464, 34, false, in(mx, my, 316, 604, 464, 34));
        centered(g, "Сброс настроек", 548, 612, 18);

        card(g, 804, 604, 464, 34, true, in(mx, my, 804, 604, 464, 34));
        centered(g, "Сохранить настройки", 1036, 612, 18);

        card(g, 316, 644, 464, 34, false, in(mx, my, 316, 644, 464, 34));
        centered(g, "Информация о версии v1.0", 548, 652, 18);

        card(g, 804, 644, 464, 34, false, in(mx, my, 804, 644, 464, 34));
        centered(g, "Вернуть стандартный вид", 1036, 652, 18);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean slide(double mx, double my) {
        for (int i = 0; i < 4; i++) {
            int y = 172 + i * 58;
            if (tab == 6 && in(mx, my, 690, y, 400, 48)) {
                double part = Math.max(0.0, Math.min(1.0, (mx - 710.0) / 360.0));
                int val = (int) Math.round(RANGE[i][0] + part * (RANGE[i][1] - RANGE[i][0]));
                Skins.set(KEYS[i], val);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = (event.x() - ox) / s;
        double my = (event.y() - oy) / s;
        if (tab == 6 && !in(mx, my, 690, 230, 400, 48)) {
            return slide(mx, my);
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return false;
        double mx = (event.x() - ox) / s;
        double my = (event.y() - oy) / s;

        if (showInfo) {
            if (in(mx, my, 615, 364, 150, 42) || !in(mx, my, 430, 175, 520, 250)) {
                showInfo = false;
            }
            return true;
        }

        // Верхние иконки
        if (in(mx, my, 1084, 24, 42, 42)) {
            Skins.set("theme", (get(5) + 1) % THEMES.length);
            Skins.save();
            flashStatus("Тема: " + THEME_NAMES[Math.floorMod(get(5), THEME_NAMES.length)]);
            return true;
        }
        if (in(mx, my, 1136, 24, 42, 42)) {
            tab = tab == 6 ? 0 : 6;
            return true;
        }
        if (in(mx, my, 1188, 24, 42, 42)) {
            showInfo = true;
            return true;
        }
        if (in(mx, my, 1244, 24, 42, 42)) {
            onClose();
            return true;
        }

        // Левые вкладки
        for (int i = 0; i < TABS.length; i++) {
            if (in(mx, my, 22, 22 + i * 66, 228, 60)) {
                tab = i;
                return true;
            }
        }

        if (tab == 6) {
            if (in(mx, my, 316, 484, 464, 48)) {
                Skins.set("glow", 1 - get(4));
                return true;
            }
            if (in(mx, my, 804, 484, 464, 48)) {
                Skins.set("theme", (get(5) + 1) % THEMES.length);
                return true;
            }
            if (in(mx, my, 316, 604, 464, 34)) {
                for (int i = 0; i < KEYS.length; i++) Skins.set(KEYS[i], DEFAULTS[i]);
                Skins.save();
                flashStatus("Настройки сброшены");
                return true;
            }
            if (in(mx, my, 804, 604, 464, 34)) {
                Skins.save();
                flashStatus("Настройки сохранены");
                return true;
            }
            if (in(mx, my, 316, 644, 464, 34)) {
                showInfo = true;
                return true;
            }
            if (in(mx, my, 804, 644, 464, 34)) {
                for (int i = 0; i < KEYS.length; i++) Skins.set(KEYS[i], DEFAULTS[i]);
                for (int slot = 0; slot < Skins.SLOTS.length; slot++) Skins.choose(slot, -1);
                changed = true;
                Skins.save();
                flashStatus("Возвращён стандартный вид");
                return true;
            }
            slide(mx, my);
            return true;
        }

        int[] slots = TAB_SLOTS[tab];
        for (int row = 0; row < slots.length; row++) {
            for (int i = 0; i < Skins.count(slots[row]); i++) {
                if (in(mx, my, tileX(i), tileY(row, i), 122, 104)) {
                    Skins.choose(slots[row], i);
                    changed = true;
                    return true;
                }
            }
        }

        if (in(mx, my, 790, 660, 200, 54)) {
            for (int slot : slots) Skins.choose(slot, -1);
            changed = true;
            flashStatus("Выбраны обычные текстуры");
        } else if (in(mx, my, 1010, 660, 200, 54)) {
            onClose();
        }
        return true;
    }

    @Override
    public void onClose() {
        super.onClose();
        Skins.save();
        if (changed) Skins.apply(minecraft);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
