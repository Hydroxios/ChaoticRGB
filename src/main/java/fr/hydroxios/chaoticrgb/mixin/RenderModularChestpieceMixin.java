package fr.hydroxios.chaoticrgb.mixin;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.vec.Matrix4;
import com.brandon3055.draconicevolution.api.modules.entities.ShieldControlEntity;
import com.brandon3055.draconicevolution.client.render.item.RenderModularChestpiece;
import fr.hydroxios.chaoticrgb.ChaoticColorData;
import fr.hydroxios.chaoticrgb.integration.DraconicBridge;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalInt;

@Mixin(value = RenderModularChestpiece.class, remap = false)
public abstract class RenderModularChestpieceMixin {
    @Unique
    private static final ThreadLocal<ItemStack> CHAOTICRGB$STACK = new ThreadLocal<>();

    @Inject(method = "renderTool", at = @At("HEAD"), remap = false)
    private void chaoticrgb$captureStack(CCRenderState ccrs, ItemStack stack, ItemDisplayContext context, Matrix4 mat, MultiBufferSource buffers, boolean gui, CallbackInfo ci) {
        CHAOTICRGB$STACK.set(stack);
    }

    @Inject(method = "renderTool", at = @At("RETURN"), remap = false)
    private void chaoticrgb$clearCapturedStack(CCRenderState ccrs, ItemStack stack, ItemDisplayContext context, Matrix4 mat, MultiBufferSource buffers, boolean gui, CallbackInfo ci) {
        CHAOTICRGB$STACK.remove();
    }

    @Redirect(
            method = "renderTool",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/brandon3055/draconicevolution/api/modules/entities/ShieldControlEntity;getShieldColour()I"
            ),
            remap = false
    )
    private int chaoticrgb$redirectShieldColor(ShieldControlEntity shieldControl) {
        ItemStack stack = CHAOTICRGB$STACK.get();
        if (stack != null && DraconicBridge.isChaoticChestpiece(stack)) {
            OptionalInt customColor = ChaoticColorData.getShieldColor(stack);
            if (customColor.isPresent()) {
                return customColor.getAsInt();
            }
        }
        return shieldControl.getShieldColour();
    }
}
