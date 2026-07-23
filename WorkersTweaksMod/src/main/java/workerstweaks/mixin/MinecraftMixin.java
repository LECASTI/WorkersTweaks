package workerstweaks.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.WorkersTweaksMod;
import workerstweaks.command.ClientCommandHandler;

@Mixin(value = Minecraft.class, remap = false)
public class MinecraftMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void onRunTick(CallbackInfo ci) {
        WorkersTweaksMod.onClientTick();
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

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String message, CallbackInfo ci) {
        if (ClientCommandHandler.handleClientCommand(message)) {
            ci.cancel();
        }
    }
}
