package fr.hydroxios.chaoticrgb.client;

import fr.hydroxios.chaoticrgb.ChaoticRGB;
import fr.hydroxios.chaoticrgb.client.screen.ChaoticColorScreen;
import fr.hydroxios.chaoticrgb.integration.DraconicBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

@EventBusSubscriber(modid = ChaoticRGB.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ChaoticRGBClientEvents {
    private static Method setWidgetPositionMethod;
    private static Field widgetXField;
    private static Field widgetYField;

    private ChaoticRGBClientEvents() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
            return;
        }
        if (!DraconicBridge.isModularItemMenu(containerScreen.getMenu())) {
            return;
        }

        ItemStack hostStack = DraconicBridge.getHostStackFromMenu(containerScreen.getMenu());
        if (!DraconicBridge.isChaoticChestpiece(hostStack)) {
            return;
        }

        int iconSize = 14;
        Supplier<int[]> anchorSupplier = () -> computeButtonAnchor(screen, containerScreen, iconSize);
        int[] initialAnchor = anchorSupplier.get();

        DeSideIconWidget iconButton = new DeSideIconWidget(
                initialAnchor[0],
                initialAnchor[1],
                iconSize,
                Component.translatable("gui.chaoticrgb.open_color"),
                () -> Minecraft.getInstance().setScreen(new ChaoticColorScreen(screen)),
                anchorSupplier);
        iconButton.setTooltip(Tooltip.create(Component.translatable("gui.chaoticrgb.open_color")));
        event.addListener(iconButton);
    }

    private static int readIntField(Object target, String fieldName, int fallback) {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.getInt(target);
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            } catch (IllegalAccessException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private static int sanitizeGuiCoord(int value, int centered, int guiSpan, int screenSpan) {
        if (value < 0 || value > screenSpan - 8) {
            return centered;
        }
        if (Math.abs(value - centered) > Math.max(64, guiSpan)) {
            return centered;
        }
        return value;
    }

    private static int[] computeButtonAnchor(Screen screen, AbstractContainerScreen<?> containerScreen, int iconSize) {
        int left = readIntField(containerScreen, "leftPos", Math.max(0, (screen.width - 176) / 2));
        int top = readIntField(containerScreen, "topPos", Math.max(0, (screen.height - 166) / 2));
        int imageWidth = readIntField(containerScreen, "imageWidth", 176);
        int imageHeight = readIntField(containerScreen, "imageHeight", 166);

        int centeredLeft = Math.max(0, (screen.width - imageWidth) / 2);
        int centeredTop = Math.max(0, (screen.height - imageHeight) / 2);
        left = sanitizeGuiCoord(left, centeredLeft, imageWidth, screen.width);
        top = sanitizeGuiCoord(top, centeredTop, imageHeight, screen.height);

        int right = left + imageWidth;
        int buttonX = right;
        int buttonY = screen.height - 225;

        int sideColumnX = Integer.MAX_VALUE;
        for (GuiEventListener child : screen.children()) {
            if (!(child instanceof AbstractWidget widget) || child instanceof DeSideIconWidget) {
                continue;
            }
            if (widget.getX() < right - 2 || widget.getX() > right + 26) {
                continue;
            }
            if (widget.getWidth() > 22 || widget.getHeight() > 22) {
                continue;
            }
            sideColumnX = Math.min(sideColumnX, widget.getX());
        }

        if (sideColumnX != Integer.MAX_VALUE) {
            int sideColumnBottom = Integer.MIN_VALUE;
            for (GuiEventListener child : screen.children()) {
                if (!(child instanceof AbstractWidget widget) || child instanceof DeSideIconWidget) {
                    continue;
                }
                if (Math.abs(widget.getX() - sideColumnX) > 2) {
                    continue;
                }
                if (widget.getWidth() > 22 || widget.getHeight() > 22) {
                    continue;
                }
                if (widget.getY() < top - 2 || widget.getY() > top + 64) {
                    continue;
                }
                sideColumnBottom = Math.max(sideColumnBottom, widget.getY() + widget.getHeight());
            }
            if (sideColumnBottom != Integer.MIN_VALUE) {
                buttonY = sideColumnBottom + 2;
            }
        }

        buttonX = Mth.clamp(buttonX, 2, screen.width - iconSize - 2);
        buttonY = Mth.clamp(buttonY, 2, screen.height - iconSize - 2);
        return new int[] { buttonX, buttonY };
    }

    private static void moveWidget(AbstractWidget widget, int x, int y) {
        try {
            if (setWidgetPositionMethod == null) {
                setWidgetPositionMethod = AbstractWidget.class.getMethod("setPosition", int.class, int.class);
                setWidgetPositionMethod.setAccessible(true);
            }
            setWidgetPositionMethod.invoke(widget, x, y);
            return;
        } catch (Throwable ignored) {
        }

        try {
            if (widgetXField == null || widgetYField == null) {
                widgetXField = AbstractWidget.class.getDeclaredField("x");
                widgetYField = AbstractWidget.class.getDeclaredField("y");
                widgetXField.setAccessible(true);
                widgetYField.setAccessible(true);
            }
            widgetXField.setInt(widget, x);
            widgetYField.setInt(widget, y);
        } catch (Throwable ignored) {
        }
    }

    private static final class DeSideIconWidget extends AbstractWidget {
        private final Runnable onPress;
        private final Supplier<int[]> anchorSupplier;

        private DeSideIconWidget(int x, int y, int size, Component message, Runnable onPress,
                Supplier<int[]> anchorSupplier) {
            super(x, y, size, size, message);
            this.onPress = onPress;
            this.anchorSupplier = anchorSupplier;
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int[] anchor = this.anchorSupplier.get();
            moveWidget(this, anchor[0], anchor[1]);

            int x = getX();
            int y = getY();
            int w = this.width;
            int h = this.height;

            boolean hover = this.isHoveredOrFocused();
            int border = hover ? 0xFF2F9BFF : 0xFF1A4D8C;
            int borderDark = 0xFF0B203D;
            int bgOuter = hover ? 0xFF141A25 : 0xFF11161F;
            int bgInner = hover ? 0xFF1B2330 : 0xFF181F2A;

            guiGraphics.fill(x, y, x + w, y + h, borderDark);
            guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, bgOuter);
            guiGraphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, bgInner);
            guiGraphics.fill(x, y, x + w, y + 1, border);
            guiGraphics.fill(x, y, x + 1, y + h, border);
            guiGraphics.fill(x + w - 1, y, x + w, y + h, 0xFF0D2D58);
            guiGraphics.fill(x, y + h - 1, x + w, y + h, 0xFF0D2D58);

            int cx1 = x + 4;
            int cx2 = x + w - 4;
            guiGraphics.fill(cx1, y + 3, cx2, y + 5, 0xFFDF4F4F);
            guiGraphics.fill(cx1, y + 6, cx2, y + 8, 0xFF4DD06A);
            guiGraphics.fill(cx1, y + 9, cx2, y + 11, 0xFF4A82F2);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            this.onPress.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            narrationElementOutput.add(NarratedElementType.TITLE, this.getMessage());
        }
    }
}
