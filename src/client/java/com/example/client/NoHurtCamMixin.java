package com.example.mixin.client;

import com.example.client.VisualSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class NoHurtCamMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void onBobHurt(PoseStack matrices, float tickDelta, CallbackInfo ci) {
        VisualSystem.VisualModule nhc = VisualSystem.getModule("NoHurtCam");
        if (nhc != null && nhc.enabled) {
            ci.cancel();
        }
    }
}
