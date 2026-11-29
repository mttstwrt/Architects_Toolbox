package com.ArchitectsToolbox.mixin;

import com.ArchitectsToolbox.render.WorldRenderLayer;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Notes the projection the level is about to be drawn with, which line clipping needs. {@code renderLevel} applies view
 * bobbing and screen distortion to a local copy of the camera's projection, so the matrix is read, unchanged, where
 * that copy is uploaded.
 */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer"))
    private Matrix4f architects_toolbox$levelProjection(Matrix4f projection) {
        WorldRenderLayer.levelProjection(projection);
        return projection;
    }
}
