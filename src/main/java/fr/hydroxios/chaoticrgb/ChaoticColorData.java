package fr.hydroxios.chaoticrgb;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.OptionalInt;

public final class ChaoticColorData {
    public static final String ROOT_TAG = "chaoticrgb";
    public static final String COLOR_TAG = "shader_color";
    public static final String YOLO_MODE_TAG = "yolo_mode";

    private ChaoticColorData() {
    }

    public static OptionalInt getColor(ItemStack stack) {
        if (stack.isEmpty()) {
            return OptionalInt.empty();
        }

        CompoundTag root = readRootTag(stack);
        if (!root.contains(ROOT_TAG, Tag.TAG_COMPOUND)) {
            return OptionalInt.empty();
        }

        CompoundTag chaoticTag = root.getCompound(ROOT_TAG);
        if (!chaoticTag.contains(COLOR_TAG, Tag.TAG_INT)) {
            return OptionalInt.empty();
        }

        return OptionalInt.of(chaoticTag.getInt(COLOR_TAG));
    }

    public static OptionalInt getShieldColor(ItemStack stack) {
        if (isYoloMode(stack)) {
            return OptionalInt.of(currentYoloColor());
        }
        return getColor(stack);
    }

    public static boolean isYoloMode(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        CompoundTag root = readRootTag(stack);
        if (!root.contains(ROOT_TAG, Tag.TAG_COMPOUND)) {
            return false;
        }

        CompoundTag chaoticTag = root.getCompound(ROOT_TAG);
        return chaoticTag.getBoolean(YOLO_MODE_TAG);
    }

    public static void setColor(ItemStack stack, int rgb) {
        if (stack.isEmpty()) {
            return;
        }

        CompoundTag root = readRootTag(stack);
        CompoundTag chaoticTag = root.contains(ROOT_TAG, Tag.TAG_COMPOUND) ? root.getCompound(ROOT_TAG) : new CompoundTag();

        chaoticTag.putInt(COLOR_TAG, toArgb(rgb));
        chaoticTag.remove(YOLO_MODE_TAG);
        root.put(ROOT_TAG, chaoticTag);
        writeRootTag(stack, root);
    }

    public static void setYoloMode(ItemStack stack, boolean enabled) {
        if (stack.isEmpty()) {
            return;
        }

        CompoundTag root = readRootTag(stack);
        CompoundTag chaoticTag = root.contains(ROOT_TAG, Tag.TAG_COMPOUND) ? root.getCompound(ROOT_TAG) : new CompoundTag();

        if (enabled) {
            chaoticTag.putBoolean(YOLO_MODE_TAG, true);
        } else {
            chaoticTag.remove(YOLO_MODE_TAG);
        }

        if (chaoticTag.isEmpty()) {
            root.remove(ROOT_TAG);
        } else {
            root.put(ROOT_TAG, chaoticTag);
        }
        writeRootTag(stack, root);
    }

    public static void clearColor(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        CompoundTag root = readRootTag(stack);
        if (!root.contains(ROOT_TAG, Tag.TAG_COMPOUND)) {
            return;
        }

        CompoundTag chaoticTag = root.getCompound(ROOT_TAG);
        chaoticTag.remove(COLOR_TAG);
        chaoticTag.remove(YOLO_MODE_TAG);
        if (chaoticTag.isEmpty()) {
            root.remove(ROOT_TAG);
        } else {
            root.put(ROOT_TAG, chaoticTag);
        }

        writeRootTag(stack, root);
    }

    public static int toArgb(int rgb) {
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    public static int toRgb(int argb) {
        return argb & 0x00FFFFFF;
    }

    private static int currentYoloColor() {
        long cycleMillis = 2500L;
        float hue = (System.currentTimeMillis() % cycleMillis) / (float) cycleMillis;
        return toArgb(hsvToRgb(hue, 0.9F, 1.0F));
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float scaledHue = hue * 6.0F;
        int sector = (int) Math.floor(scaledHue);
        float fraction = scaledHue - sector;
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - fraction * saturation);
        float t = value * (1.0F - (1.0F - fraction) * saturation);

        return switch (sector % 6) {
            case 0 -> packRgb(value, t, p);
            case 1 -> packRgb(q, value, p);
            case 2 -> packRgb(p, value, t);
            case 3 -> packRgb(p, q, value);
            case 4 -> packRgb(t, p, value);
            default -> packRgb(value, p, q);
        };
    }

    private static int packRgb(float red, float green, float blue) {
        int r = Math.round(red * 255.0F) & 0xFF;
        int g = Math.round(green * 255.0F) & 0xFF;
        int b = Math.round(blue * 255.0F) & 0xFF;
        return (r << 16) | (g << 8) | b;
    }

    private static CompoundTag readRootTag(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag();
    }

    private static void writeRootTag(ItemStack stack, CompoundTag rootTag) {
        if (rootTag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
            return;
        }
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(rootTag));
    }
}
