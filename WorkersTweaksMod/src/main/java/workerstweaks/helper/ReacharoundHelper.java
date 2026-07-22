package workerstweaks.helper;

import workerstweaks.WorkersTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;

public class ReacharoundHelper {

    public static boolean updateReacharound(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.currentWorld == null) {
            return false;
        }

        // Must have reacharound option enabled
        if (!WorkersTweaksMod.optionReacharound.value) {
            return false;
        }

        // Must hold a placeable block
        ItemStack heldItem = mc.thePlayer.inventory.getCurrentItem();
        if (heldItem == null || !(heldItem.getItem() instanceof ItemBlock)) {
            return false;
        }

        World world = mc.currentWorld;
        Player player = mc.thePlayer;

        // Determine standing block Y
        int footX = MathHelper.floor(player.x);
        int footY = MathHelper.floor(player.y - 0.5);
        int footZ = MathHelper.floor(player.z);

        int standingBlockY = footY;
        if (world.isAirBlock(footX, standingBlockY, footZ)) {
            standingBlockY -= 1;
        }

        // If player is floating in mid-air with no ground under feet, disable reacharound
        if (world.isAirBlock(footX, standingBlockY, footZ)) {
            return false;
        }

        float yaw = player.yRot;
        float pitch = player.xRot;

        int dirX = 0;
        int dirZ = 0;

        float wrapYaw = (yaw % 360 + 360) % 360;
        if (wrapYaw >= 45 && wrapYaw < 135) {
            dirX = -1; // West (-X)
        } else if (wrapYaw >= 135 && wrapYaw < 225) {
            dirZ = -1; // North (-Z)
        } else if (wrapYaw >= 225 && wrapYaw < 315) {
            dirX = 1;  // East (+X)
        } else {
            dirZ = 1;  // South (+Z)
        }

        int targetX = footX + dirX;
        int targetY = standingBlockY; // Horizontal reacharound (same layer as standing block)
        int targetZ = footZ + dirZ;

        // Downward vertical reacharound when looking down (pitch >= 45 degrees)
        if (pitch >= 45.0f) {
            targetY = standingBlockY - 1; // 1 layer BELOW standing block
        }

        // If target block is air, activate reacharound override
        if (world.isAirBlock(targetX, targetY, targetZ)) {
            mc.bridgePos.set(targetX, targetY, targetZ);
            mc.canBridge = true;
            mc.objectMouseOver = null; // Forces BTA to use bridgePos for outline and right-click place
            return true;
        }

        return false;
    }
}
