package fr.hydroxios.chaoticrgb.client.screen;

import fr.hydroxios.chaoticrgb.ChaoticColorData;
import fr.hydroxios.chaoticrgb.integration.DraconicBridge;
import fr.hydroxios.chaoticrgb.network.ChaoticColorPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.OptionalInt;
import java.util.function.IntConsumer;

public class ChaoticColorScreen extends Screen {
    private static final int PANEL_WIDTH = 286;
    private static final int PANEL_HEIGHT = 176;

    private static final int DEFAULT_RGB = 0xD12020;
    private static final int PANEL_BG = 0xFF373737;
    private static final int DARK_INSET = 0xFF1E1E1E;
    private static final int PANEL_BORDER_LIGHT = 0xFF5A5A5A;
    private static final int PANEL_BORDER_DARK = 0xFF1E1E1E;
    private static final int ACCENT_GOLD = 0xFFD1A000;
    private static final int ACCENT_CYAN = 0xFF00FFFF;

    private final Screen parent;
    private final ItemStack hostStack;
    private int red;
    private int green;
    private int blue;
    private int panelX;
    private int panelY;
    private boolean yoloMode;
    private boolean pendingServerSync;
    private Button resetButton;
    private Button yoloButton;
    private Button cancelButton;
    private int mouseX;
    private int mouseY;

    public ChaoticColorScreen(Screen parent) {
        super(Component.translatable("screen.chaoticrgb.title"));
        this.parent = parent;

        ItemStack hostStack = ItemStack.EMPTY;
        if (parent instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> containerScreen) {
            hostStack = DraconicBridge.getHostStackFromMenu(containerScreen.getMenu());
        }
        this.hostStack = hostStack;
        OptionalInt saved = ChaoticColorData.getColor(this.hostStack);
        int color = saved.isPresent() ? ChaoticColorData.toRgb(saved.getAsInt()) : DEFAULT_RGB;
        this.yoloMode = ChaoticColorData.isYoloMode(this.hostStack);
        this.red = (color >> 16) & 0xFF;
        this.green = (color >> 8) & 0xFF;
        this.blue = color & 0xFF;
    }

    @Override
    protected void init() {
        panelX = (this.width - PANEL_WIDTH) / 2;
        panelY = (this.height - PANEL_HEIGHT) / 2;

        int sliderX = panelX + 16;
        int sliderY = panelY + 40;
        int sliderWidth = 170;

        this.addRenderableWidget(new RgbSlider(sliderX, sliderY, sliderWidth, 18,
                Component.translatable("screen.chaoticrgb.red"), red, 0xFFCC2A2A, value -> red = value,
                this::onSliderValueChanged));
        this.addRenderableWidget(new RgbSlider(sliderX, sliderY + 26, sliderWidth, 18,
                Component.translatable("screen.chaoticrgb.green"), green, 0xFF2FB34A, value -> green = value,
                this::onSliderValueChanged));
        this.addRenderableWidget(new RgbSlider(sliderX, sliderY + 52, sliderWidth, 18,
                Component.translatable("screen.chaoticrgb.blue"), blue, 0xFF2A6FCC, value -> blue = value,
                this::onSliderValueChanged));

        int buttonY = panelY + PANEL_HEIGHT - 26;
        resetButton = this.addRenderableWidget(
                Button.builder(Component.translatable("screen.chaoticrgb.reset"), btn -> {
                    ChaoticColorData.clearColor(this.hostStack);
                    this.yoloMode = false;
                    this.pendingServerSync = false;
                    PacketDistributor.sendToServer(new ChaoticColorPayload(0, true, false));
                    this.minecraft.setScreen(parent);
                })
                        .bounds(panelX + 14, buttonY, 80, 20)
                        .build());

        yoloButton = this.addRenderableWidget(
                Button.builder(yoloButtonMessage(), btn -> toggleYoloMode())
                        .bounds(panelX + 103, buttonY, 80, 20)
                        .build());

        cancelButton = this.addRenderableWidget(
                Button.builder(Component.translatable("screen.chaoticrgb.cancel"),
                        btn -> this.minecraft.setScreen(parent))
                        .bounds(panelX + 192, buttonY, 80, 20)
                        .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        drawBackdrop(guiGraphics, mouseX, mouseY, partialTick);
        drawPanel(guiGraphics);
        drawPreview(guiGraphics);
        drawFooterHint(guiGraphics);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Keep Screen#render from drawing the default background over our custom panel.
    }

    @Override
    public void onClose() {
        syncColorToServerIfPending();
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseReleased(mouseX, mouseY, button);
        syncColorToServerIfPending();
        return handled;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        boolean handled = super.keyReleased(keyCode, scanCode, modifiers);
        syncColorToServerIfPending();
        return handled;
    }

    private int composeRgb() {
        return (Mth.clamp(red, 0, 255) << 16) | (Mth.clamp(green, 0, 255) << 8) | Mth.clamp(blue, 0, 255);
    }

    private void onSliderValueChanged() {
        this.yoloMode = false;
        updateYoloButtonMessage();
        ChaoticColorData.setColor(this.hostStack, composeRgb());
        this.pendingServerSync = true;
    }

    private void syncColorToServerIfPending() {
        if (!this.pendingServerSync) {
            return;
        }
        PacketDistributor.sendToServer(new ChaoticColorPayload(composeRgb(), false, false));
        this.pendingServerSync = false;
    }

    private void toggleYoloMode() {
        this.yoloMode = !this.yoloMode;
        this.pendingServerSync = false;
        if (this.yoloMode) {
            ChaoticColorData.setYoloMode(this.hostStack, true);
            PacketDistributor.sendToServer(new ChaoticColorPayload(composeRgb(), false, true));
        } else {
            ChaoticColorData.setColor(this.hostStack, composeRgb());
            PacketDistributor.sendToServer(new ChaoticColorPayload(composeRgb(), false, false));
        }
        updateYoloButtonMessage();
    }

    private Component yoloButtonMessage() {
        return Component.translatable(this.yoloMode ? "screen.chaoticrgb.yolo_on" : "screen.chaoticrgb.yolo_off");
    }

    private void updateYoloButtonMessage() {
        if (this.yoloButton != null) {
            this.yoloButton.setMessage(yoloButtonMessage());
        }
    }

    private void drawBackdrop(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x40000000); // Standard background dim
    }

    private void drawPanel(GuiGraphics guiGraphics) {
        int x = panelX;
        int y = panelY;
        int w = PANEL_WIDTH;
        int h = PANEL_HEIGHT;

        // Main Panel
        guiGraphics.fill(x, y, x + w, y + h, PANEL_BG);
        guiGraphics.fill(x, y, x + w, y + 1, PANEL_BORDER_LIGHT);
        guiGraphics.fill(x, y, x + 1, y + h, PANEL_BORDER_LIGHT);
        guiGraphics.fill(x + w - 1, y, x + w, y + h, PANEL_BORDER_DARK);
        guiGraphics.fill(x, y + h - 1, x + w, y + h, PANEL_BORDER_DARK);

        guiGraphics.drawCenteredString(this.font, this.title, x + (w / 2), y + 8, 0xFFD0D0D0);

        // Central dark inset container
        drawInsetRect(guiGraphics, x + 8, y + 24, w - 16, h - 56);

        // Horizontal separators for list items
        for (int i = 1; i < 3; i++) {
            int lineY = y + 40 + i * 26 - 4;
            guiGraphics.fill(x + 10, lineY, x + w - 10, lineY + 1, 0xFF282828);
        }
    }

    // Simplified rectangular rendering
    private void drawInsetRect(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.fill(x, y, x + w, y + h, 0xFF141414);
        guiGraphics.fill(x, y, x + w, y + 1, 0xFF000000);
        guiGraphics.fill(x, y, x + 1, y + h, 0xFF000000);
        guiGraphics.fill(x + w - 1, y, x + w, y + h, 0xFF404040);
        guiGraphics.fill(x, y + h - 1, x + w, y + h, 0xFF404040);
    }

    private void drawPreview(GuiGraphics guiGraphics) {
        int x = panelX + 210;
        int y = panelY + 40;

        drawInsetRect(guiGraphics, x, y, 68, 78);

        if (this.minecraft.player != null) {
            // Render player preview with correct signature (likely 1.20.2+ or 1.21)
            // Signature: (GuiGraphics, int x1, int y1, int x2, int y2, int scale, float
            // xRot, float mouseX, float mouseY, LivingEntity)
            InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, x + 2, y + 2, x + 66, y + 76, 30, 0.0625F,
                    (float) mouseX, (float) mouseY, this.minecraft.player);
        }
    }

    private void drawFooterHint(GuiGraphics guiGraphics) {
        drawWidgetFrame(guiGraphics, resetButton);
        drawWidgetFrame(guiGraphics, yoloButton);
        drawWidgetFrame(guiGraphics, cancelButton);
    }

    private void drawWidgetFrame(GuiGraphics guiGraphics, AbstractWidget widget) {
        if (widget == null || !widget.visible) {
            return;
        }
        int x = widget.getX();
        int y = widget.getY();
        int w = widget.getWidth();
        int h = widget.getHeight();

        // Standard DE border highlight for active widgets
        if (widget.isHoveredOrFocused()) {
            guiGraphics.renderOutline(x - 1, y - 1, w + 2, h + 2, ACCENT_GOLD);
        }
    }

    private static class RgbSlider extends AbstractSliderButton {
        private final Component label;
        private final int barColor;
        private final IntConsumer setter;
        private final Runnable onValueChanged;

        private RgbSlider(int x, int y, int width, int height, Component label, int value, int barColor,
                IntConsumer setter, Runnable onValueChanged) {
            super(x, y, width, height, Component.empty(), Mth.clamp(value, 0, 255) / 255D);
            this.label = label;
            this.barColor = barColor;
            this.setter = setter;
            this.onValueChanged = onValueChanged;
            this.updateValue();
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(label.getString() + ": " + this.currentValue()));
        }

        @Override
        protected void applyValue() {
            this.updateValue();
            this.updateMessage();
            this.onValueChanged.run();
        }

        private void updateValue() {
            setter.accept(this.currentValue());
        }

        private int currentValue() {
            return Mth.clamp((int) Math.round(this.value * 255D), 0, 255);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY();
            int w = this.width;
            int h = this.height;

            // List-item style background
            if (this.isHoveredOrFocused()) {
                guiGraphics.fill(x - 4, y - 2, x + w + 4, y + h + 2, 0x20FFFFFF);
            }

            // Labels matching capacitor screen
            guiGraphics.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, label, x + (w / 2), y - 2,
                    ACCENT_GOLD);
            guiGraphics.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font,
                    String.valueOf(this.currentValue()), x + (w / 2), y + 7, ACCENT_CYAN);

            // Subtle slider bar below
            int barY = y + 17;
            guiGraphics.fill(x, barY, x + w, barY + 1, 0xFF000000);
            int fillW = Mth.clamp((int) Math.round(w * this.value), 0, w);
            guiGraphics.fill(x, barY, x + fillW, barY + 1, 0xFF000000 | barColor);
        }
    }
}
