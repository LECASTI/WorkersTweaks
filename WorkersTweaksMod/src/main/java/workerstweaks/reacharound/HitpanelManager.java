package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.List;

public class HitpanelManager {

    public static boolean debugMode = true;
    public static int scanRadius = 4;
    private static final List<Hitpanel> activePanels = new ArrayList<>();

    public static List<Hitpanel> getActivePanels() {
        return activePanels;
    }

    public static void updatePanels(Minecraft mc) {
        activePanels.clear();
        if (mc == null || mc.thePlayer == null || mc.currentWorld == null) {
            return;
        }

        World world = mc.currentWorld;
        Player player = mc.thePlayer;

        int playerX = MathHelper.floor(player.x);
        int playerY = MathHelper.floor(player.y);
        int playerZ = MathHelper.floor(player.z);

        // Scan blocks in radius
        for (int x = playerX - scanRadius; x <= playerX + scanRadius; x++) {
            for (int y = playerY - scanRadius; y <= playerY + scanRadius; y++) {
                for (int z = playerZ - scanRadius; z <= playerZ + scanRadius; z++) {
                    // Must be a solid non-air block
                    if (!world.isAirBlock(x, y, z) && world.isBlockNormalCube(x, y, z)) {
                        generatePanelsForBlock(world, x, y, z);
                    }
                }
            }
        }
    }

    private static void generatePanelsForBlock(World world, int x, int y, int z) {
        // ------------------------------------------------------------------------
        // 16x4 Side Reacharound Panels (Bottom edge of side face: Y to Y+0.25, jutting 0.25 OUT into air)
        // ------------------------------------------------------------------------

        // North (-Z) face exposed to air
        if (world.isAirBlock(x, y, z - 1)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x, y, z - 0.25, x + 1.0, y + 0.25, z,
                x, y, z, x, y, z - 1, Side.NORTH
            ));
        }

        // South (+Z) face exposed to air
        if (world.isAirBlock(x, y, z + 1)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x, y, z + 1.0, x + 1.0, y + 0.25, z + 1.25,
                x, y, z, x, y, z + 1, Side.SOUTH
            ));
        }

        // West (-X) face exposed to air
        if (world.isAirBlock(x - 1, y, z)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x - 0.25, y, z, x, y + 0.25, z + 1.0,
                x, y, z, x - 1, y, z, Side.WEST
            ));
        }

        // East (+X) face exposed to air
        if (world.isAirBlock(x + 1, y, z)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x + 1.0, y, z, x + 1.25, y + 0.25, z + 1.0,
                x, y, z, x + 1, y, z, Side.EAST
            ));
        }

        // ------------------------------------------------------------------------
        // 16x2 Top Edge Downward Panels (Top edge of side face: Y+0.75 to Y+1.0, jutting 0.25 OUT into air)
        // ------------------------------------------------------------------------
        if (world.isAirBlock(x, y + 1, z)) {
            // Top-North edge (adjacent to air at x, y, z-1)
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 0.75, z - 0.25, x + 1.0, y + 1.0, z,
                    x, y, z, x, y - 1, z - 1, Side.TOP
                ));
            }
            // Top-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 0.75, z + 1.0, x + 1.0, y + 1.0, z + 1.25,
                    x, y, z, x, y - 1, z + 1, Side.TOP
                ));
            }
            // Top-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x - 0.25, y + 0.75, z, x, y + 1.0, z + 1.0,
                    x, y, z, x - 1, y - 1, z, Side.TOP
                ));
            }
            // Top-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x + 1.0, y + 0.75, z, x + 1.25, y + 1.0, z + 1.0,
                    x, y, z, x + 1, y - 1, z, Side.TOP
                ));
            }
        }
    }

    public static Hitpanel findTargetHitpanel(Vector3dc origin, Vector3dc dir, double reach) {
        Hitpanel closest = null;
        double closestDist = Double.MAX_VALUE;

        for (Hitpanel panel : activePanels) {
            double dist = panel.intersectRay(origin, dir, reach);
            if (dist >= 0 && dist < closestDist) {
                closestDist = dist;
                closest = panel;
            }
        }

        return closest;
    }
}
