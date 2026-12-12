package artifacts.mixins.client;

import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import artifacts.client.WornArtifactRenderer;

/** Draws a worn glove over the first person arm. */
@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer {

    @Inject(method = "renderFirstPersonArm", at = @At("TAIL"))
    private void artifacts$renderGlove(EntityPlayer player, CallbackInfo ci) {
        WornArtifactRenderer.renderFirstPersonGlove((RenderPlayer) (Object) this, player);
    }
}
