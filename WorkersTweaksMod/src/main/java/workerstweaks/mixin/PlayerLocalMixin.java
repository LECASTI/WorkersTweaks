package workerstweaks.mixin;

import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.command.ClientCommandHandler;

@Mixin(value = PlayerLocal.class, remap = false)
public class PlayerLocalMixin {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String message, CallbackInfo ci) {
        PlayerLocal player = (PlayerLocal) (Object) this;
        if (ClientCommandHandler.handleClientCommand(message)) {
            player.addToSendHistory(message);
            ci.cancel();
        }
    }
}
