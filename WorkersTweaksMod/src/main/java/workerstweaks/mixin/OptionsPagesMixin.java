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
        cleanOptions();
    }

    private static void cleanOptions() {
        try {
            java.lang.reflect.Field categoryComponentsField = OptionsCategory.class.getDeclaredField("components");
            categoryComponentsField.setAccessible(true);

            java.lang.reflect.Field booleanOptionField = BooleanOptionComponent.class.getDeclaredField("option");
            booleanOptionField.setAccessible(true);

            java.lang.reflect.Field keyBindingField = KeyBindingComponent.class.getDeclaredField("keyBinding");
            keyBindingField.setAccessible(true);

            net.minecraft.client.gui.options.data.OptionsPage[] pages = {
                OptionsPages.GENERAL,
                OptionsPages.PLAYER,
                OptionsPages.AUDIO,
                OptionsPages.VIDEO,
                OptionsPages.CONTROLS,
                OptionsPages.ACCESSIBILITY,
                OptionsPages.ASSET_PACKS,
                OptionsPages.LANGUAGE,
                OptionsPages.SEARCH,
                OptionsPages.DEBUG
            };

            for (net.minecraft.client.gui.options.data.OptionsPage page : pages) {
                if (page == null || page.getComponents() == null) continue;
                
                // Clean page level components
                java.util.List<OptionsComponent> pageComponents = page.getComponents();
                cleanComponentList(pageComponents, categoryComponentsField, booleanOptionField, keyBindingField);
            }
            WorkersTweaksMod.LOGGER.info("[WorkersTweaks] Hiding BTA native Easy Bridge options completed.");
        } catch (Exception e) {
            WorkersTweaksMod.LOGGER.warn("[WorkersTweaks] Failed to hide BTA Easy Bridge options: " + e.getMessage());
        }
    }

    private static void cleanComponentList(
            java.util.List<OptionsComponent> list,
            java.lang.reflect.Field categoryComponentsField,
            java.lang.reflect.Field booleanOptionField,
            java.lang.reflect.Field keyBindingField) throws Exception {
        
        java.util.Iterator<OptionsComponent> it = list.iterator();
        while (it.hasNext()) {
            OptionsComponent comp = it.next();
            if (comp instanceof OptionsCategory category) {
                // Get inner list
                java.util.List<OptionsComponent> catList = (java.util.List<OptionsComponent>) categoryComponentsField.get(category);
                if (catList != null) {
                    cleanComponentList(catList, categoryComponentsField, booleanOptionField, keyBindingField);
                }
            } else if (comp instanceof BooleanOptionComponent boc) {
                Object opt = booleanOptionField.get(boc);
                if (opt == net.minecraft.client.option.GameSettings.EASY_BRIDGE ||
                    opt == net.minecraft.client.option.GameSettings.EASY_BRIDGE_OUTLINE) {
                    it.remove();
                }
            } else if (comp instanceof KeyBindingComponent kbc) {
                Object kb = keyBindingField.get(kbc);
                if (kb == net.minecraft.client.option.GameSettings.KEY_EASY_BRIDGE) {
                    it.remove();
                }
            }
        }
    }
}
