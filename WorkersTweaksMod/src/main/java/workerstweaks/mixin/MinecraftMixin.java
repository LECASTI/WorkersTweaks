package workerstweaks.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.WorkersTweaksMod;

@Mixin(value = Minecraft.class, remap = false)
public class MinecraftMixin {

    @Shadow
    private int mouseTicksRan;

    @Shadow
    public int ticksRan;

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onRunTick(CallbackInfo ci) {
        WorkersTweaksMod.onClientTick();

        // Native Right-Click Hold Repeat Interval Adjustment:
        // When reacharound bridging is active and right-click is held down,
        // reduce native right-click repeat interval from 4 ticks (200ms) down to 2 ticks (100ms).
        if (WorkersTweaksMod.optionReacharound.value && WorkersTweaksMod.currentTargetedPanel != null) {
            if (GameSettings.KEY_INTERACT != null && GameSettings.KEY_INTERACT.isPressed()) {
                int elapsed = this.ticksRan - this.mouseTicksRan;
                if (elapsed >= 2 && elapsed < 4) {
                    this.mouseTicksRan = this.ticksRan - 4; // Trick BTA into triggering native clickMouse(1) on this tick
                }
            }
        }
    }

    @Inject(method = "clickMouse", at = @At("HEAD"))
    private void onClickMouse(int button, boolean flag, boolean flag1, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        // Kill BTA native bridge
        mc.canBridge = false;

        if (button == 1) { // Right click
            WorkersTweaksMod.handleRightClick();
        }
    }
}
