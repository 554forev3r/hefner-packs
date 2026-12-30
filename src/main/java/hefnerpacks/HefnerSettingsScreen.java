package hefnerpacks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class HefnerSettingsScreen extends Screen {
    private static final String PACK_VERSION = "v1.0";
    private final Screen parent;
    private final HefnerConfig cfg = HefnerConfig.INSTANCE;
    private final SnowOverlay snowOverlay = new SnowOverlay();

    private int panelX, panelY, panelW, panelH;
    private int contentX, contentW;
    private String draggingSlider = null;
    private String toastMessage = "";
    private long toastEndTime = 0;

    public HefnerSettingsScreen(Screen parent) {
        super(Text.literal("Hefner packs - Настройки"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelW = Math.min(460, this.width - 40);
        this.panelH = Math.min(280, this.height - 30);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;
        this.contentX = this.panelX + 18;
        this.contentW = this.panelW - 36;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        float scale = cfg.menuScale / 100.0f;
        float centerX = this.width / 2.0f;
        float centerY = this.height / 2.0f;
        matrices.translate(centerX, centerY, 0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-centerX, -centerY, 0);

        int alpha = (int) ((cfg.opacity / 100.0f) * 255);
        int bgWithAlpha = (alpha << 24) | (cfg.theme.bg & 0x00FFFFFF);
        int accent = cfg.theme.accent;

        if (cfg.glowEnabled) {
            drawRect(context, panelX - 2, panelY - 2, panelW + 4, panelH + 4, (0x44 << 24) | (accent & 0x00FFFFFF));
        }

        drawRect(context, panelX, panelY, panelW, panelH, bgWithAlpha);
        drawOutline(context, panelX, panelY, panelW, panelH, accent);

        snowOverlay.render(context, panelX, panelY, panelW, panelH, cfg.snowIntensity, delta);

        drawScaledText(context, "Hefner packs", contentX, panelY + 12, accent, 1.1f);
        drawScaledText(context, "Настройки", contentX, panelY + 25, 0xFFCBD5E1, 0.78f);

        int closeX = panelX + panelW - 24;
        int closeY = panelY + 10;
        drawRect(context, closeX, closeY, 16, 16, isHovered(mouseX, mouseY, closeX, closeY, 16, 16) ? 0xFFEF4444 : 0x55000000);
        drawScaledText(context, "×", closeX + 5, closeY + 4, 0xFFFFFFFF, 0.9f);

        int y = panelY + 40;

        // Блок 1: Основные настройки
        drawSectionBox(context, contentX, y, contentW, 92, accent);
        drawScaledText(context, "Основные настройки", contentX + 10, y + 6, accent, 0.8f);
        drawSliderRow(context, "Прозрачность интерфейса", contentX + 10, y + 22, contentW - 20, cfg.opacity, 20, 100, "%", accent);
        drawSliderRow(context, "Размер меню", contentX + 10, y + 39, contentW - 20, cfg.menuScale, 60, 140, "%", accent);
        drawToggleRow(context, "Свечение", contentX + 10, y + 56, contentW - 20, cfg.glowEnabled, accent);
        drawSliderRow(context, "Интенсивность снегопада", contentX + 10, y + 73, contentW - 20, cfg.snowIntensity, 0, 100, "%", accent);

        y += 98;

        // Блок 2: Внешний вид
        drawSectionBox(context, contentX, y, contentW, 54, accent);
        drawScaledText(context, "Внешний вид", contentX + 10, y + 6, accent, 0.8f);
        drawThemeSelectorRow(context, "Цветовая тема", contentX + 10, y + 21, contentW - 20, cfg.theme, accent);
        drawSliderRow(context, "Скругление рамок", contentX + 10, y + 38, contentW - 20, cfg.cornerRadius, 0, 24, "px", accent);

        y += 60;

        // Блок 3: Дополнительно
        drawSectionBox(context, contentX, y, contentW, 64, accent);
        drawScaledText(context, "Дополнительно", contentX + 10, y + 6, accent, 0.8f);

        int btnW = (contentW - 28) / 2;
        int btnH = 18;
        int col1 = contentX + 10;
        int col2 = col1 + btnW + 8;

        drawActionButton(context, "Сброс настроек", col1, y + 20, btnW, btnH, mouseX, mouseY, accent);
        drawActionButton(context, "Сохранить настройки", col2, y + 20, btnW, btnH, mouseX, mouseY, accent);
        drawActionButton(context, "Информация о версии " + PACK_VERSION, col1, y + 41, btnW, btnH, mouseX, mouseY, accent);
        drawActionButton(context, "Вернуть стандартный вид", col2, y + 41, btnW, btnH, mouseX, mouseY, accent);

        if (System.currentTimeMillis() < toastEndTime && !toastMessage.isEmpty()) {
            int tw = (int) (textRenderer.getWidth(toastMessage) * 0.78f) + 16;
            int tx = panelX + (panelW - tw) / 2;
            int ty = panelY + panelH - 18;
            drawRect(context, tx, ty, tw, 14, 0xCC000000);
            drawScaledText(context, toastMessage, tx + 8, ty + 4, 0xFFFFFFFF, 0.78f);
        }

        matrices.pop();
    }

    private void drawScaledText(DrawContext context, String text, float x, float y, int color, float scale) {
        MatrixStack m = context.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1.0f);
        context.drawText(this.textRenderer, text, 0, 0, color, false);
        m.pop();
    }

    private void drawSectionBox(DrawContext context, int x, int y, int w, int h, int accent) {
        drawRect(context, x, y, w, h, 0x33000000);
        drawOutline(context, x, y, w, h, (0x55 << 24) | (accent & 0x00FFFFFF));
    }

    private void drawSliderRow(DrawContext context, String label, int x, int y, int w, int value, int min, int max, String suffix, int accent) {
        drawScaledText(context, label, x, y + 2, 0xFFE2E8F0, 0.76f);
        int barW = 120;
        int barX = x + w - barW - 38;
        int barY = y + 4;
        int barH = 4;

        context.fill(barX, barY, barX + barW, barY + barH, 0x55FFFFFF);
        float ratio = (float) (value - min) / (max - min);
        int fillW = (int) (barW * ratio);
        context.fill(barX, barY, barX + fillW, barY + barH, accent);
        context.fill(barX + fillW - 3, barY - 2, barX + fillW + 3, barY + barH + 2, 0xFFFFFFFF);

        int valBoxX = x + w - 32;
        drawRect(context, valBoxX, y, 32, 12, 0x44000000);
        drawScaledText(context, value + suffix, valBoxX + 4, y + 3, 0xFFFFFFFF, 0.72f);
    }

    private void drawToggleRow(DrawContext context, String label, int x, int y, int w, boolean state, int accent) {
        drawScaledText(context, label, x, y + 2, 0xFFE2E8F0, 0.76f);
        int tw = 26, th = 12;
        int tx = x + w - tw;
        drawRect(context, tx, y, tw, th, state ? accent : 0x55FFFFFF);
        int knobX = state ? tx + tw - 10 : tx + 2;
        drawRect(context, knobX, y + 2, 8, 8, 0xFFFFFFFF);
    }

    private void drawThemeSelectorRow(DrawContext context, String label, int x, int y, int w, HefnerConfig.Theme currentTheme, int accent) {
        drawScaledText(context, label, x, y + 2, 0xFFE2E8F0, 0.76f);
        int selW = 110;
        int selX = x + w - selW;
        drawRect(context, selX, y - 1, selW, 13, (0x66 << 24) | (accent & 0x00FFFFFF));

        drawScaledText(context, "<", selX + 5, y + 2, 0xFFFFFFFF, 0.78f);
        drawScaledText(context, ">", selX + selW - 10, y + 2, 0xFFFFFFFF, 0.78f);

        // Цветная точка-превью темы
        drawRect(context, selX + 16, y + 2, 6, 6, currentTheme.accent);
        float textW = textRenderer.getWidth(currentTheme.label) * 0.74f;
        drawScaledText(context, currentTheme.label, selX + (selW - textW) / 2f + 4, y + 2.5f, 0xFFFFFFFF, 0.74f);
    }

    private void drawActionButton(DrawContext context, String text, int x, int y, int w, int h, int mx, int my, int accent) {
        boolean hov = isHovered(mx, my, x, y, w, h);
        int bg = hov ? (0xAA << 24) | (accent & 0x00FFFFFF) : (0x55 << 24) | (cfg.theme.secondary & 0x00FFFFFF);
        drawRect(context, x, y, w, h, bg);
        drawOutline(context, x, y, w, h, accent);

        float textW = textRenderer.getWidth(text) * 0.72f;
        drawScaledText(context, text, x + (w - textW) / 2f, y + 6, 0xFFFFFFFF, 0.72f);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        float scale = cfg.menuScale / 100.0f;
        double mx = ((mouseX - this.width / 2.0) / scale) + this.width / 2.0;
        double my = ((mouseY - this.height / 2.0) / scale) + this.height / 2.0;

        if (isHovered(mx, my, panelX + panelW - 24, panelY + 10, 16, 16)) {
            this.close();
            return true;
        }

        int y = panelY + 40;
        int rowW = contentW - 20;
        int rowX = contentX + 10;
        int barX = rowX + rowW - 120 - 38;

        if (isHovered(mx, my, barX, y + 22, 120, 12)) { draggingSlider = "opacity"; updateSlider(mx, barX); return true; }
        if (isHovered(mx, my, barX, y + 39, 120, 12)) { draggingSlider = "scale"; updateSlider(mx, barX); return true; }
        if (isHovered(mx, my, barX, y + 73, 120, 12)) { draggingSlider = "snow"; updateSlider(mx, barX); return true; }

        if (isHovered(mx, my, rowX + rowW - 26, y + 56, 26, 12)) {
            cfg.glowEnabled = !cfg.glowEnabled;
            return true;
        }

        y += 98;
        int selX = rowX + rowW - 110;
        if (isHovered(mx, my, selX, y + 20, 20, 14)) { cfg.theme = cfg.theme.prev(); return true; }
        if (isHovered(mx, my, selX + 90, y + 20, 20, 14)) { cfg.theme = cfg.theme.next(); return true; }
        if (isHovered(mx, my, barX, y + 38, 120, 12)) { draggingSlider = "radius"; updateSlider(mx, barX); return true; }

        y += 60;
        int btnW = (contentW - 28) / 2;
        int col1 = contentX + 10;
        int col2 = col1 + btnW + 8;

        if (isHovered(mx, my, col1, y + 20, btnW, 18)) {
            cfg.resetAll();
            showToast("Настройки сброшены");
            return true;
        }
        if (isHovered(mx, my, col2, y + 20, btnW, 18)) {
            HefnerConfig.save();
            showToast("Настройки сохранены");
            return true;
        }
        if (isHovered(mx, my, col1, y + 41, btnW, 18)) {
            showToast("Hefner packs " + PACK_VERSION + " | Made by sosonut554");
            return true;
        }
        if (isHovered(mx, my, col2, y + 41, btnW, 18)) {
            cfg.resetAppearance();
            showToast("Стандартный вид восстановлен");
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != null) {
            float scale = cfg.menuScale / 100.0f;
            double mx = ((mouseX - this.width / 2.0) / scale) + this.width / 2.0;
            int barX = (contentX + 10) + (contentW - 20) - 120 - 38;
            updateSlider(mx, barX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSlider = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(double mx, int barX) {
        double ratio = Math.max(0.0, Math.min(1.0, (mx - barX) / 120.0));
        switch (draggingSlider) {
            case "opacity" -> cfg.opacity = 20 + (int) Math.round(ratio * 80);
            case "scale"   -> cfg.menuScale = 60 + (int) Math.round(ratio * 80);
            case "snow"    -> cfg.snowIntensity = (int) Math.round(ratio * 100);
            case "radius"  -> cfg.cornerRadius = (int) Math.round(ratio * 24);
        }
    }

    private void showToast(String msg) {
        this.toastMessage = msg;
        this.toastEndTime = System.currentTimeMillis() + 2200;
    }

    private void drawRect(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + h, color);
    }

    private void drawOutline(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public void close() {
        HefnerConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
