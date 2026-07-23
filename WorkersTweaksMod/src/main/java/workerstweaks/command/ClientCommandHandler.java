package workerstweaks.command;

import net.minecraft.client.Minecraft;
import workerstweaks.WorkersTweaksMod;
import workerstweaks.reacharound.HitpanelManager;

public class ClientCommandHandler {

    /**
     * Intercepts player chat input on client side.
     * Returns true if command was handled on client (canceling server transmission).
     */
    public static boolean handleClientCommand(String message) {
        if (message == null || (!message.startsWith("/wt") && !message.startsWith("/workerstweaks"))) {
            return false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return true;
        }

        String[] parts = message.trim().split("\\s+");
        String subCommand = parts.length > 1 ? parts[1].toLowerCase() : "help";

        switch (subCommand) {
            case "debug":
                HitpanelManager.debugMode = !HitpanelManager.debugMode;
                mc.thePlayer.sendMessage("§e[WorkersTweaks] Hitpanel debug rendering: " + 
                    (HitpanelManager.debugMode ? "§aENABLED" : "§cDISABLED"));
                break;

            case "radius":
                if (parts.length > 2) {
                    try {
                        int r = Integer.parseInt(parts[2]);
                        HitpanelManager.scanRadius = Math.max(1, Math.min(16, r));
                        mc.thePlayer.sendMessage("§e[WorkersTweaks] Scan radius set to: §a" + HitpanelManager.scanRadius);
                    } catch (NumberFormatException e) {
                        mc.thePlayer.sendMessage("§c[WorkersTweaks] Invalid radius integer: " + parts[2]);
                    }
                } else {
                    mc.thePlayer.sendMessage("§e[WorkersTweaks] Current scan radius: §a" + HitpanelManager.scanRadius);
                }
                break;

            case "reacharound":
                WorkersTweaksMod.optionReacharound.value = !WorkersTweaksMod.optionReacharound.value;
                mc.thePlayer.sendMessage("§e[WorkersTweaks] Reacharound feature: " + 
                    (WorkersTweaksMod.optionReacharound.value ? "§aENABLED" : "§cDISABLED"));
                break;

            case "help":
            default:
                mc.thePlayer.sendMessage("§b=== WorkersTweaks Client Debug Commands ===");
                mc.thePlayer.sendMessage("§e/wt debug §7- Toggle 3D hitpanel visualization");
                mc.thePlayer.sendMessage("§e/wt radius <1-16> §7- Set hitpanel scan radius");
                mc.thePlayer.sendMessage("§e/wt reacharound §7- Toggle reacharound placement");
                break;
        }

        return true;
    }
}
