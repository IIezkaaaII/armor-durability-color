package com.example.armordurabilitycolor.mixin;

import com.example.armordurabilitycolor.ArmorDurabilityColorClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {

    private static final ThreadLocal<Integer> CURRENT_DURABILITY_TINT = ThreadLocal.withInitial(() -> -1);

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("HEAD")
    )
    private <S> void armordurabilitycolor$captureTint(
        EquipmentClientInfo.LayerType layerType,
        ResourceKey<EquipmentAsset> equipmentAssetId,
        Model<? super S> model,
        S state,
        ItemStack itemStack,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        @Nullable Identifier playerTextureOverride,
        int outlineColor,
        int order,
        CallbackInfo ci
    ) {
        if (layerType != EquipmentClientInfo.LayerType.HUMANOID
            && layerType != EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS) {
            CURRENT_DURABILITY_TINT.set(-1);
            return;
        }

        if (ArmorDurabilityColorClient.ONLY_OTHERS && state instanceof AvatarRenderState avatarState) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && avatarState.id == mc.player.getId()) {
                CURRENT_DURABILITY_TINT.set(-1);
                return;
            }
        }

        CURRENT_DURABILITY_TINT.set(ArmorDurabilityColorClient.getDurabilityTintArgb(itemStack));
    }

    @Inject(
        method = "getColorForLayer",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void armordurabilitycolor$applyLayerTint(
        EquipmentClientInfo.Layer layer,
        int dyeColor,
        CallbackInfoReturnable<Integer> cir
    ) {
        int tint = CURRENT_DURABILITY_TINT.get();
        if (tint != -1) {
            cir.setReturnValue(tint);
        }
    }

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("RETURN")
    )
    private <S> void armordurabilitycolor$clearTint(
        EquipmentClientInfo.LayerType layerType,
        ResourceKey<EquipmentAsset> equipmentAssetId,
        Model<? super S> model,
        S state,
        ItemStack itemStack,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        @Nullable Identifier playerTextureOverride,
        int outlineColor,
        int order,
        CallbackInfo ci
    ) {
        CURRENT_DURABILITY_TINT.set(-1);
    }
}
