package workerstweaks.gui;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.ComponentAnchor;
import net.minecraft.client.gui.hud.component.HudComponentMovable;
import net.minecraft.client.gui.hud.component.layout.Layout;
import net.minecraft.client.gui.hud.component.layout.LayoutSnap;
import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.core.net.command.TextFormatting;
import workerstweaks.WorkersTweaksMod;

public class HudComponentReacharound extends HudComponentMovable {

    public static final OptionBoolean optionMonochrome    = new OptionBoolean("option.workerstweaks.hud_monochrome", false);
    public static final OptionBoolean optionHideOff       = new OptionBoolean("option.workerstweaks.hud_hide_off", false);
    public static final OptionBoolean optionHideAll       = new OptionBoolean("option.workerstweaks.hud_hide_all", false);
    public static final OptionBoolean optionToggleMessage = new OptionBoolean("option.workerstweaks.toggle_message", true);

    public HudComponentReacharound(String key, Layout layout) {
        super(key, 48, 10, layout);
        this.addOptionComponentSupplier(() -> new BooleanOptionComponent(optionMonochrome));
        this.addOptionComponentSupplier(() -> new BooleanOptionComponent(optionHideOff));
        this.addOptionComponentSupplier(() -> new BooleanOptionComponent(optionHideAll));
        this.addOptionComponentSupplier(() -> new BooleanOptionComponent(optionToggleMessage));
        this.addAttachedKeyBinding(WorkersTweaksMod.KEY_TOGGLE_REACHAROUND, () -> new KeyBindingComponent(WorkersTweaksMod.KEY_TOGGLE_REACHAROUND));
    }

    public static LayoutSnap getDefaultLayout() {
        return new LayoutSnap(null, ComponentAnchor.TOP_CENTER, ComponentAnchor.TOP_CENTER, 0, 2);
    }

    @Override
    public boolean isVisible() {
        return mc != null && mc.thePlayer != null && GameSettings.IMMERSIVE_MODE.drawOverlays();
    }

    @Override
    public void render(HudIngame hud, int width, int height, float partialTicks) {
        if (mc == null || mc.font == null || getLayout() == null) return;

        if (optionHideAll.value) return; // Completely hide when Hide Indicator is enabled

        boolean enabled = WorkersTweaksMod.optionReacharound.value;
        if (!enabled && optionHideOff.value) return; // Completely hide in-game when OFF if hideOff is enabled

        int renderX = getLayout().getComponentX(this, width);
        int renderY = getLayout().getComponentY(this, height);

        String color;
        if (optionMonochrome.value) {
            color = TextFormatting.WHITE.toString();
        } else {
            color = enabled ? TextFormatting.GREEN.toString() : TextFormatting.RED.toString();
        }
        String label = color + (enabled ? "[RA ON]" : "[RA OFF]");

        int textWidth = mc.font.stringWidth(label);
        int centeredX = renderX + (this.getBaseXSize() - textWidth) / 2;

        mc.font.render(label, centeredX, renderY).setShadow().call();
    }

    @Override
    public void renderPreview(Gui gui, Layout layout, int width, int height) {
        if (mc == null || mc.font == null || layout == null) return;
        int renderX = layout.getComponentX(this, width);
        int renderY = layout.getComponentY(this, height);

        boolean enabled = WorkersTweaksMod.optionReacharound.value;
        String color;
        if (optionHideAll.value || (!enabled && optionHideOff.value)) {
            color = TextFormatting.GRAY.toString(); // Dimmed gray preview when hidden by options
        } else if (optionMonochrome.value) {
            color = TextFormatting.WHITE.toString();
        } else {
            color = enabled ? TextFormatting.GREEN.toString() : TextFormatting.RED.toString();
        }
        String label = color + (enabled ? "[RA ON]" : "[RA OFF]");

        int textWidth = mc.font.stringWidth(label);
        int centeredX = renderX + (this.getBaseXSize() - textWidth) / 2;

        mc.font.render(label, centeredX, renderY).setShadow().call();
    }
}
