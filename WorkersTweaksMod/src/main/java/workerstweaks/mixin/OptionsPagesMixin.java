package workerstweaks.mixin;

import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.components.OptionsComponent;
import net.minecraft.client.gui.options.data.OptionsPages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import workerstweaks.WorkersTweaksMod;

@Mixin(value = OptionsPages.class, remap = false)
public class OptionsPagesMixin {

    @Inject(method = "init", at = @At("TAIL"))
    private static void registerModKeys(CallbackInfo ci) {
        if (OptionsPages.GENERAL != null && OptionsPages.GENERAL.getComponents() != null) {
            for (OptionsComponent component : OptionsPages.GENERAL.getComponents()) {
                if (component instanceof OptionsCategory category) {
                    // First category in General page is Gameplay category
                    category.withComponent(new BooleanOptionComponent(WorkersTweaksMod.optionReacharound));
                    break;
                }
            }
        }
        if (OptionsPages.CONTROLS != null && OptionsPages.CONTROLS.getComponents() != null) {
            for (OptionsComponent component : OptionsPages.CONTROLS.getComponents()) {
                if (component instanceof OptionsCategory category) {
                    category.withComponent(new KeyBindingComponent(WorkersTweaksMod.KEY_TOGGLE_REACHAROUND));
                    break;
                }
            }
        }
    }
}
