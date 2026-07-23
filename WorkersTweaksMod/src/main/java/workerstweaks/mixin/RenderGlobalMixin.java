package workerstweaks.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.RenderGlobal;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.core.util.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.WorkersTweaksMod;
import workerstweaks.reacharound.Hitpanel;
import workerstweaks.reacharound.HitpanelRenderer;

@Mixin(value = RenderGlobal.class, remap = false)
public class RenderGlobalMixin {

    @Shadow
    private Minecraft mc;

    @Inject(method = "drawSelectionBox", at = @At("HEAD"))
    private void onDrawSelectionBox(ICamera camera, HitResult hitResult, float partialTicks, CallbackInfo ci) {
        Hitpanel targeted = WorkersTweaksMod.currentTargetedPanel;
        HitpanelRenderer.renderPanels(mc, partialTicks, targeted);
    }
}
