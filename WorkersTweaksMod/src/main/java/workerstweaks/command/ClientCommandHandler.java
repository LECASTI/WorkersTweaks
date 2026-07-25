package workerstweaks.command;

import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.TextFormatting;
import workerstweaks.WTConfig;
import workerstweaks.WorkersTweaksMod;
import workerstweaks.gui.HudComponentReacharound;
import workerstweaks.reacharound.HitpanelManager;

public class ClientCommandHandler {

    /**
     * Intercepts player chat input on client side for /wt and /helpwt commands.
     * Returns true if command was handled on client (canceling server transmission).
     */
    public static boolean handleClientCommand(String message) {
        if (message == null) return false;

        String msg = message.trim();
        if (!msg.startsWith("/wt") && !msg.startsWith("/helpwt")) {
            return false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return true;
        }

        if (msg.equalsIgnoreCase("/helpwt")) {
            printHelp(mc);
            return true;
        }

        String[] parts = msg.split("\\s+");
        String subCommand = parts.length > 1 ? parts[1].toLowerCase() : "help";

        switch (subCommand) {
            case "reset":
                HitpanelManager.resetDefaults();
                WorkersTweaksMod.optionReacharound.value = true;
                HudComponentReacharound.optionMonochrome.value = false;
                HudComponentReacharound.optionHideOff.value = false;
                HudComponentReacharound.optionHideAll.value = false;
                HudComponentReacharound.optionToggleMessage.value = true;
                WTConfig.save();
                mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.GREEN + "All configuration parameters reset to default values.");
                break;

            case "debug":
                HitpanelManager.debugMode = !HitpanelManager.debugMode;
                mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hitpanel debug rendering: " + 
                    (HitpanelManager.debugMode ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
                // debug mode is intentionally not persisted (dev-only toggle)
                break;

            case "radius":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.scanRadius = 4;
                        WTConfig.save();
                        mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Scan radius reset to default: " + TextFormatting.BLUE + "4" + TextFormatting.WHITE + " blocks");
                    } else {
                        try {
                            int r = Integer.parseInt(parts[2]);
                            HitpanelManager.scanRadius = Math.max(1, Math.min(16, r));
                            WTConfig.save();
                            mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Scan radius set to: " + TextFormatting.BLUE + HitpanelManager.scanRadius + TextFormatting.WHITE + " blocks");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage(TextFormatting.RED + "[WorkersTweaks] Invalid radius integer: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current scan radius: " + TextFormatting.BLUE + HitpanelManager.scanRadius + TextFormatting.WHITE + " blocks");
                }
                break;

            case "pitch":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.pitchThreshold = 85.0f;
                        WTConfig.save();
                        mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Downward pitch threshold reset to default: " + TextFormatting.BLUE + "85.0°");
                    } else {
                        try {
                            float p = Float.parseFloat(parts[2]);
                            HitpanelManager.pitchThreshold = Math.max(0.0f, Math.min(90.0f, p));
                            WTConfig.save();
                            mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Downward pitch threshold set to: " + TextFormatting.BLUE + HitpanelManager.pitchThreshold + "°");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage(TextFormatting.RED + "[WorkersTweaks] Invalid pitch float: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current downward pitch threshold: " + TextFormatting.BLUE + HitpanelManager.pitchThreshold + "°");
                }
                break;

            case "overlap":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.overlapAngle = 2.0f;
                        WTConfig.save();
                        mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Face overlap tolerance reset to default: " + TextFormatting.BLUE + "2.0°");
                    } else {
                        try {
                            float o = Float.parseFloat(parts[2]);
                            HitpanelManager.overlapAngle = Math.max(0.0f, Math.min(90.0f, o));
                            WTConfig.save();
                            mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Face overlap tolerance set to: " + TextFormatting.BLUE + HitpanelManager.overlapAngle + "°");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage(TextFormatting.RED + "[WorkersTweaks] Invalid overlap float: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current overlap tolerance: " + TextFormatting.BLUE + HitpanelManager.overlapAngle + "°");
                }
                break;

            case "reacharound":
                WorkersTweaksMod.optionReacharound.value = !WorkersTweaksMod.optionReacharound.value;
                WTConfig.save();
                if (HudComponentReacharound.optionToggleMessage.value) {
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Reacharound: " + 
                        (WorkersTweaksMod.optionReacharound.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
                }
                break;

            case "size":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.panelExtent = 0.50f;
                        WTConfig.save();
                        mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Panel extent reset to default: " + TextFormatting.BLUE + "0.5" + TextFormatting.WHITE + " blocks");
                    } else {
                        try {
                            float s = Float.parseFloat(parts[2]);
                            HitpanelManager.panelExtent = Math.max(0.05f, Math.min(1.0f, s));
                            WTConfig.save();
                            mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Panel extent set to: " + TextFormatting.BLUE + HitpanelManager.panelExtent + TextFormatting.WHITE + " blocks");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage(TextFormatting.RED + "[WorkersTweaks] Invalid size float: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current panel extent: " + TextFormatting.BLUE + HitpanelManager.panelExtent + TextFormatting.WHITE + " blocks");
                }
                break;

            case "hide":
                if (parts.length > 2 && parts[2].equalsIgnoreCase("reset")) {
                    HudComponentReacharound.optionHideAll.value = false;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator label reset to default: " + TextFormatting.RED + "DISABLED");
                } else {
                    HudComponentReacharound.optionHideAll.value = !HudComponentReacharound.optionHideAll.value;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator label: " + 
                        (HudComponentReacharound.optionHideAll.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
                }
                break;

            case "hideoff":
                if (parts.length > 2 && parts[2].equalsIgnoreCase("reset")) {
                    HudComponentReacharound.optionHideOff.value = false;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator when reacharound is OFF reset to default: " + TextFormatting.RED + "DISABLED");
                } else {
                    HudComponentReacharound.optionHideOff.value = !HudComponentReacharound.optionHideOff.value;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator when reacharound is OFF: " + 
                        (HudComponentReacharound.optionHideOff.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
                }
                break;

            case "togglemsg":
                if (parts.length > 2 && parts[2].equalsIgnoreCase("reset")) {
                    HudComponentReacharound.optionToggleMessage.value = true;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Show toggle chat message reset to default: " + TextFormatting.GREEN + "ENABLED");
                } else {
                    HudComponentReacharound.optionToggleMessage.value = !HudComponentReacharound.optionToggleMessage.value;
                    WTConfig.save();
                    mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Show toggle chat message: " + 
                        (HudComponentReacharound.optionToggleMessage.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
                }
                break;

            case "help":
            default:
                printHelp(mc);
                break;
        }

        return true;
    }

    public static void printHelp(Minecraft mc) {
        if (mc == null || mc.thePlayer == null) return;
        mc.thePlayer.sendMessage(TextFormatting.PURPLE + "=== WorkersTweaks Configuration Commands ===");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt debug " + TextFormatting.WHITE + "- Toggle 3D hitpanel rendering");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt radius [1-16|reset] " + TextFormatting.WHITE + "- View/Set scan radius (current: " + TextFormatting.BLUE + HitpanelManager.scanRadius + TextFormatting.WHITE + ")");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt pitch [0-90|reset] " + TextFormatting.WHITE + "- View/Set downward pitch threshold (current: " + TextFormatting.BLUE + HitpanelManager.pitchThreshold + "°" + TextFormatting.WHITE + ")");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt overlap [0-90|reset] " + TextFormatting.WHITE + "- View/Set face overlap tolerance (current: " + TextFormatting.BLUE + HitpanelManager.overlapAngle + "°" + TextFormatting.WHITE + ")");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt size [0.05-1.0|reset] " + TextFormatting.WHITE + "- View/Set hitpanel extent in blocks (current: " + TextFormatting.BLUE + HitpanelManager.panelExtent + TextFormatting.WHITE + ")");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt reacharound " + TextFormatting.WHITE + "- Toggle reacharound feature");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt hide " + TextFormatting.WHITE + "- Toggle hiding indicator label completely");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt hideoff " + TextFormatting.WHITE + "- Toggle hiding indicator label when reacharound is OFF");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt togglemsg " + TextFormatting.WHITE + "- Toggle chat message when reacharound state changes");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/wt reset " + TextFormatting.WHITE + "- Reset all settings to defaults");
        mc.thePlayer.sendMessage(TextFormatting.BLUE + "/helpwt " + TextFormatting.WHITE + "- Display this help menu");
    }
}
