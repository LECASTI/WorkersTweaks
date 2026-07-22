package workerstweaks.mixin;

import net.minecraft.client.gui.hud.HudIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import workerstweaks.gui.IHudIngame;

@Mixin(value = HudIngame.class, remap = false)
public class HudIngameMixin implements IHudIngame {
    @Shadow private String recordPlaying;
    @Shadow private int recordPlayingUpFor;
    @Shadow private boolean colorString;

    @Override
    public void workerstweaks$setOverlayMessage(String message, boolean rainbow) {
        this.recordPlaying = message;
        this.recordPlayingUpFor = 60;
        this.colorString = rainbow;
    }
}
