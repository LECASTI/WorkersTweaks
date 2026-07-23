package workerstweaks.command;

import net.minecraft.client.Minecraft;
import workerstweaks.WorkersTweaksMod;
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
                mc.thePlayer.sendMessage("§e[WorkersTweaks] §aAll configuration parameters reset to default values.");
                break;

            case "debug":
                HitpanelManager.debugMode = !HitpanelManager.debugMode;
                mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Hitpanel debug rendering: " + 
                    (HitpanelManager.debugMode ? "§aENABLED" : "§cDISABLED"));
                break;

            case "radius":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.scanRadius = 4;
                        mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Scan radius reset to default: §a4 blocks");
                    } else {
                        try {
                            int r = Integer.parseInt(parts[2]);
                            HitpanelManager.scanRadius = Math.max(1, Math.min(16, r));
                            mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Scan radius set to: §a" + HitpanelManager.scanRadius + " blocks");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage("§c[WorkersTweaks] Invalid radius integer: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Current scan radius: §a" + HitpanelManager.scanRadius + " blocks");
                }
                break;

            case "pitch":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.pitchThreshold = 85.0f;
                        mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Downward pitch threshold reset to default: §a85.0°");
                    } else {
                        try {
                            float p = Float.parseFloat(parts[2]);
                            HitpanelManager.pitchThreshold = Math.max(0.0f, Math.min(90.0f, p));
                            mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Downward pitch threshold set to: §a" + HitpanelManager.pitchThreshold + "°");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage("§c[WorkersTweaks] Invalid pitch float: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Current downward pitch threshold: §a" + HitpanelManager.pitchThreshold + "°");
                }
                break;

            case "overlap":
                if (parts.length > 2) {
                    if (parts[2].equalsIgnoreCase("reset")) {
                        HitpanelManager.overlapAngle = 4.0f;
                        mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Face overlap tolerance reset to default: §a4.0°");
                    } else {
                        try {
                            float o = Float.parseFloat(parts[2]);
                            HitpanelManager.overlapAngle = Math.max(0.0f, Math.min(90.0f, o));
                            mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Face overlap tolerance set to: §a" + HitpanelManager.overlapAngle + "°");
                        } catch (NumberFormatException e) {
                            mc.thePlayer.sendMessage("§c[WorkersTweaks] Invalid overlap float: " + parts[2]);
                        }
                    }
                } else {
                    mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Current overlap tolerance: §a" + HitpanelManager.overlapAngle + "°");
                }
                break;

            case "reacharound":
                WorkersTweaksMod.optionReacharound.value = !WorkersTweaksMod.optionReacharound.value;
                mc.thePlayer.sendMessage("§e[WorkersTweaks] §7Reacharound feature: " + 
                    (WorkersTweaksMod.optionReacharound.value ? "§aENABLED" : "§cDISABLED"));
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
        mc.thePlayer.sendMessage("§e=== WorkersTweaks Configuration Commands ===");
        mc.thePlayer.sendMessage("§b/wt debug §7- Toggle 3D hitpanel rendering");
        mc.thePlayer.sendMessage("§b/wt radius [1-16|reset] §7- View/Set scan radius (current: §a" + HitpanelManager.scanRadius + "§7)");
        mc.thePlayer.sendMessage("§b/wt pitch [0-90|reset] §7- View/Set downward pitch threshold (current: §a" + HitpanelManager.pitchThreshold + "°§7)");
        mc.thePlayer.sendMessage("§b/wt overlap [0-90|reset] §7- View/Set face overlap tolerance (current: §a" + HitpanelManager.overlapAngle + "°§7)");
        mc.thePlayer.sendMessage("§b/wt reacharound §7- Toggle reacharound feature");
        mc.thePlayer.sendMessage("§b/wt reset §7- Reset all settings to defaults");
        mc.thePlayer.sendMessage("§b/helpwt §7- Display this help menu");
    }
}
