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

    public static void setColor(ItemStack stack, int rgb) {
        if (stack.isEmpty()) {
            return;
        }

        CompoundTag root = readRootTag(stack);
        CompoundTag chaoticTag = root.contains(ROOT_TAG, Tag.TAG_COMPOUND) ? root.getCompound(ROOT_TAG) : new CompoundTag();

        chaoticTag.putInt(COLOR_TAG, toArgb(rgb));
        root.put(ROOT_TAG, chaoticTag);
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
