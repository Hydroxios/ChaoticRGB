package fr.hydroxios.chaoticrgb.integration;

import fr.hydroxios.chaoticrgb.ChaoticColorData;
import fr.hydroxios.chaoticrgb.ChaoticRGB;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class DraconicBridge {
    public static final ResourceLocation CHAOTIC_CHESTPIECE_ID = ResourceLocation.fromNamespaceAndPath("draconicevolution", "chaotic_chestpiece");

    public static final String MODULAR_MENU_CLASS = "com.brandon3055.draconicevolution.inventory.ModularItemMenu";

    private static Field hostStackField;
    private static Field playerSlotField;
    private static Method getStackInSlotMethod;
    private static Method setStackInSlotMethod;

    private DraconicBridge() {
    }

    public static boolean isModularItemMenu(AbstractContainerMenu menu) {
        return menu != null && hasClassInHierarchy(menu.getClass(), MODULAR_MENU_CLASS);
    }

    public static ItemStack getHostStackFromMenu(AbstractContainerMenu menu) {
        if (!isModularItemMenu(menu)) {
            return ItemStack.EMPTY;
        }
        try {
            return (ItemStack) getHostStackField(menu).get(menu);
        } catch (Throwable throwable) {
            ChaoticRGB.LOGGER.debug("Failed to fetch DE hostStack field", throwable);
            return ItemStack.EMPTY;
        }
    }

    public static boolean isChaoticChestpiece(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return CHAOTIC_CHESTPIECE_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean applyColorToOpenMenu(ServerPlayer player, int rgb, boolean clear, boolean yoloMode) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!isModularItemMenu(menu)) {
            return false;
        }

        try {
            Object playerSlot = getPlayerSlotField(menu).get(menu);
            ItemStack hostStack = (ItemStack) getGetStackInSlotMethod(playerSlot).invoke(playerSlot, player);
            if (hostStack == null || hostStack.isEmpty() || !isChaoticChestpiece(hostStack)) {
                return false;
            }

            if (clear) {
                ChaoticColorData.clearColor(hostStack);
            } else if (yoloMode) {
                ChaoticColorData.setYoloMode(hostStack, true);
            } else {
                ChaoticColorData.setColor(hostStack, rgb);
            }

            getSetStackInSlotMethod(playerSlot).invoke(playerSlot, player, hostStack);
            getHostStackField(menu).set(menu, hostStack);

            player.getInventory().setChanged();
            menu.broadcastChanges();
            return true;
        } catch (Throwable throwable) {
            ChaoticRGB.LOGGER.error("Unable to apply chaotic color to DE menu host stack", throwable);
            return false;
        }
    }

    private static Field getHostStackField(AbstractContainerMenu menu) throws NoSuchFieldException {
        if (hostStackField == null) {
            hostStackField = findField(menu.getClass(), "hostStack");
        }
        return hostStackField;
    }

    private static Field getPlayerSlotField(AbstractContainerMenu menu) throws NoSuchFieldException {
        if (playerSlotField == null) {
            playerSlotField = findField(menu.getClass(), "slot");
        }
        return playerSlotField;
    }

    private static Method getGetStackInSlotMethod(Object playerSlot) throws NoSuchMethodException {
        if (getStackInSlotMethod == null) {
            getStackInSlotMethod = findMethod(playerSlot.getClass(), "getStackInSlot", net.minecraft.world.entity.player.Player.class);
        }
        return getStackInSlotMethod;
    }

    private static Method getSetStackInSlotMethod(Object playerSlot) throws NoSuchMethodException {
        if (setStackInSlotMethod == null) {
            setStackInSlotMethod = findMethod(playerSlot.getClass(), "setStackInSlot", net.minecraft.world.entity.player.Player.class, ItemStack.class);
        }
        return setStackInSlotMethod;
    }

    private static boolean hasClassInHierarchy(Class<?> type, String expectedClassName) {
        Class<?> cursor = type;
        while (cursor != null) {
            if (expectedClassName.equals(cursor.getName())) {
                return true;
            }
            cursor = cursor.getSuperclass();
        }
        return false;
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        Class<?> cursor = type;
        while (cursor != null) {
            try {
                Field field = cursor.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    private static Method findMethod(Class<?> type, String methodName, Class<?>... params) throws NoSuchMethodException {
        Class<?> cursor = type;
        while (cursor != null) {
            try {
                Method method = cursor.getDeclaredMethod(methodName, params);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchMethodException(methodName);
    }

}
