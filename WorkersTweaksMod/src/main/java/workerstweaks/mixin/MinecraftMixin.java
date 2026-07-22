package workerstweaks.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.WorkersTweaksMod;

@Mixin(value = Minecraft.class, remap = false)
public class MinecraftMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onRunTick(CallbackInfo ci) {
        WorkersTweaksMod.onClientTick();
    }

    @Inject(method = "clickMouse", at = @At("HEAD"))
    private void onClickMouse(int button, boolean flag, boolean flag1, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (button == 1) {
            workerstweaks.helper.ReacharoundHelper.updateReacharound(mc);
        }
    }
}
