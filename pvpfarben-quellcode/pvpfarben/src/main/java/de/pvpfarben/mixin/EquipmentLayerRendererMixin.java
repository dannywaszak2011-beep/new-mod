package de.pvpfarben.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.pvpfarben.Config;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    @Unique
    private static final ResourceKey<EquipmentAsset> pvpfarben$ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("pvpfarben", "blast"));
    @Unique
    private static boolean pvpfarben$active;

    @Unique
    private static boolean pvpfarben$hasBlast(ItemStack stack) {
        return Config.INSTANCE.enabled && stack.getEnchantments().keySet().stream()
                .anyMatch(e -> e.is(Enchantments.BLAST_PROTECTION));
    }

    // Eigene helle Textur, damit auch dunkles Netherite klar leuchtet
    @ModifyVariable(method = "renderLayers", at = @At("HEAD"), argsOnly = true)
    private ResourceKey<EquipmentAsset> pvpfarben$swapAsset(
            ResourceKey<EquipmentAsset> original, @Local(argsOnly = true) ItemStack stack) {
        return pvpfarben$hasBlast(stack) ? pvpfarben$ASSET : original;
    }

    @Inject(method = "renderLayers", at = @At("HEAD"))
    private void pvpfarben$start(CallbackInfo ci, @Local(argsOnly = true) ItemStack stack) {
        pvpfarben$active = pvpfarben$hasBlast(stack);
    }

    @Inject(method = "renderLayers", at = @At("RETURN"))
    private void pvpfarben$end(CallbackInfo ci) {
        pvpfarben$active = false;
    }

    @ModifyReturnValue(method = "getColorForLayer", at = @At("RETURN"))
    private static int pvpfarben$color(int original) {
        return pvpfarben$active ? 0xFF000000 | Config.INSTANCE.color : original;
    }
}
