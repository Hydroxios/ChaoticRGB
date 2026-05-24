package fr.hydroxios.chaoticrgb.mixin;

import com.brandon3055.draconicevolution.api.modules.entities.ShieldControlEntity;
import com.brandon3055.draconicevolution.client.model.ModularChestpieceModel;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.hydroxios.chaoticrgb.ChaoticColorData;
import fr.hydroxios.chaoticrgb.integration.DraconicBridge;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.OptionalInt;

@Mixin(value = ModularChestpieceModel.class, remap = false)
public abstract class ModularChestpieceModelMixin {
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/brandon3055/draconicevolution/api/modules/entities/ShieldControlEntity;getShieldColour()I"
            ),
            remap = false
    )
    private int chaoticrgb$redirectShieldColor(
            ShieldControlEntity shieldControl,
            LivingEntity entity,
            PoseStack poseStack,
            MultiBufferSource buffers,
            ItemStack stack,
            int packedLight,
            int packedOverlay,
            float partialTicks
    ) {
        if (DraconicBridge.isChaoticChestpiece(stack)) {
            OptionalInt customColor = ChaoticColorData.getShieldColor(stack);
            if (customColor.isPresent()) {
                return customColor.getAsInt();
            }
        }
        return shieldControl.getShieldColour();
    }
}
