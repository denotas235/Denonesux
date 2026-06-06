package dev.denotas.sodium2.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer {

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void sodium2$renderLevelHead(CallbackInfo ci) {
    }

    @Inject(method = "prepareCullFrustum", at = @At("HEAD"))
    private void sodium2$prepareCullFrustumHead(CallbackInfo ci) {
    }
}
