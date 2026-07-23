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
        if (mc == null || mc.thePlayer == null || mc.currentWorld == null || mc.activeCamera == null) {
            return;
        }

        World world = mc.currentWorld;
        Player player = mc.thePlayer;

        int playerX = MathHelper.floor(player.x);
        int playerY = MathHelper.floor(player.y);
        int playerZ = MathHelper.floor(player.z);

        double camX = mc.activeCamera.getX(1.0f);
        double camY = mc.activeCamera.getY(1.0f);
        double camZ = mc.activeCamera.getZ(1.0f);

        // Scan blocks in radius
        for (int x = playerX - scanRadius; x <= playerX + scanRadius; x++) {
            for (int y = playerY - scanRadius; y <= playerY + scanRadius; y++) {
                for (int z = playerZ - scanRadius; z <= playerZ + scanRadius; z++) {
                    if (!world.isAirBlock(x, y, z) && world.isBlockNormalCube(x, y, z)) {
                        generatePanelsForBlock(world, x, y, z, camX, camY, camZ);
                    }
                }
            }
        }
    }

    private static void generatePanelsForBlock(World world, int x, int y, int z, double camX, double camY, double camZ) {
        double eps = 0.01;
        double blockCenterX = x + 0.5;
        double blockCenterY = y + 0.5;
        double blockCenterZ = z + 0.5;

        double dirX = camX - blockCenterX;
        double dirY = camY - blockCenterY;
        double dirZ = camZ - blockCenterZ;

        // ------------------------------------------------------------------------
        // North (-Z) Face
        // ------------------------------------------------------------------------
        if (dirZ < 0 && world.isAirBlock(x, y, z - 1)) {
            // Top edge (air above at y+1)
            if (world.isAirBlock(x, y + 1, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0, z - eps, x + 1.0, y + 1.25, z + eps,
                    x, y, z, x, y + 1, z - 1, Side.NORTH
                ));
            }
            // Bottom edge (air below at y-1)
            if (world.isAirBlock(x, y - 1, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y - 0.25, z - eps, x + 1.0, y, z + eps,
                    x, y, z, x, y - 1, z - 1, Side.NORTH
                ));
            }
            // Left (-X) edge
            if (world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - 0.25, y, z - eps, x, y + 1.0, z + eps,
                    x, y, z, x - 1, y, z - 1, Side.NORTH
                ));
            }
            // Right (+X) edge
            if (world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0, y, z - eps, x + 1.25, y + 1.0, z + eps,
                    x, y, z, x + 1, y, z - 1, Side.NORTH
                ));
            }
        }

        // ------------------------------------------------------------------------
        // South (+Z) Face
        // ------------------------------------------------------------------------
        if (dirZ > 0 && world.isAirBlock(x, y, z + 1)) {
            // Top edge
            if (world.isAirBlock(x, y + 1, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0, z + 1.0 - eps, x + 1.0, y + 1.25, z + 1.0 + eps,
                    x, y, z, x, y + 1, z + 1, Side.SOUTH
                ));
            }
            // Bottom edge
            if (world.isAirBlock(x, y - 1, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y - 0.25, z + 1.0 - eps, x + 1.0, y, z + 1.0 + eps,
                    x, y, z, x, y - 1, z + 1, Side.SOUTH
                ));
            }
            // Left (-X) edge
            if (world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - 0.25, y, z + 1.0 - eps, x, y + 1.0, z + 1.0 + eps,
                    x, y, z, x - 1, y, z + 1, Side.SOUTH
                ));
            }
            // Right (+X) edge
            if (world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0, y, z + 1.0 - eps, x + 1.25, y + 1.0, z + 1.0 + eps,
                    x, y, z, x + 1, y, z + 1, Side.SOUTH
                ));
            }
        }

        // ------------------------------------------------------------------------
        // West (-X) Face
        // ------------------------------------------------------------------------
        if (dirX < 0 && world.isAirBlock(x - 1, y, z)) {
            // Top edge
            if (world.isAirBlock(x - 1, y + 1, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - eps, y + 1.0, z, x + eps, y + 1.25, z + 1.0,
                    x, y, z, x - 1, y + 1, z, Side.WEST
                ));
            }
            // Bottom edge
            if (world.isAirBlock(x - 1, y - 1, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - eps, y - 0.25, z, x + eps, y, z + 1.0,
                    x, y, z, x - 1, y - 1, z, Side.WEST
                ));
            }
            // Left (-Z) edge
            if (world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - eps, y, z - 0.25, x + eps, y + 1.0, z,
                    x, y, z, x - 1, y, z - 1, Side.WEST
                ));
            }
            // Right (+Z) edge
            if (world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - eps, y, z + 1.0, x + eps, y + 1.0, z + 1.25,
                    x, y, z, x - 1, y, z + 1, Side.WEST
                ));
            }
        }

        // ------------------------------------------------------------------------
        // East (+X) Face
        // ------------------------------------------------------------------------
        if (dirX > 0 && world.isAirBlock(x + 1, y, z)) {
            // Top edge
            if (world.isAirBlock(x + 1, y + 1, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0 - eps, y + 1.0, z, x + 1.0 + eps, y + 1.25, z + 1.0,
                    x, y, z, x + 1, y + 1, z, Side.EAST
                ));
            }
            // Bottom edge
            if (world.isAirBlock(x + 1, y - 1, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0 - eps, y - 0.25, z, x + 1.0 + eps, y, z + 1.0,
                    x, y, z, x + 1, y - 1, z, Side.EAST
                ));
            }
            // Left (-Z) edge
            if (world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0 - eps, y, z - 0.25, x + 1.0 + eps, y + 1.0, z,
                    x, y, z, x + 1, y, z - 1, Side.EAST
                ));
            }
            // Right (+Z) edge
            if (world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0 - eps, y, z + 1.0, x + 1.0 + eps, y + 1.0, z + 1.25,
                    x, y, z, x + 1, y, z + 1, Side.EAST
                ));
            }
        }

        // ------------------------------------------------------------------------
        // Top Face (+Y) - Spawns BOTH 16x4 Cyan AND 16x2 Magenta
        // ------------------------------------------------------------------------
        if (dirY > 0 && world.isAirBlock(x, y + 1, z)) {
            // Top-North edge
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0 - eps, z - 0.25, x + 1.0, y + 1.0 + eps, z,
                    x, y, z, x, y + 1, z - 1, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 1.0 - eps, z - 0.125, x + 1.0, y + 1.0 + eps, z,
                    x, y, z, x, y - 1, z - 1, Side.TOP
                ));
            }

            // Top-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0 - eps, z + 1.0, x + 1.0, y + 1.0 + eps, z + 1.25,
                    x, y, z, x, y + 1, z + 1, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 1.0 - eps, z + 1.0, x + 1.0, y + 1.0 + eps, z + 1.125,
                    x, y, z, x, y - 1, z + 1, Side.TOP
                ));
            }

            // Top-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - 0.25, y + 1.0 - eps, z, x, y + 1.0 + eps, z + 1.0,
                    x, y, z, x - 1, y + 1, z, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x - 0.125, y + 1.0 - eps, z, x, y + 1.0 + eps, z + 1.0,
                    x, y, z, x - 1, y - 1, z, Side.TOP
                ));
            }

            // Top-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.0, y + 1.0 - eps, z, x + 1.25, y + 1.0 + eps, z + 1.0,
                    x, y, z, x + 1, y + 1, z, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x + 1.0, y + 1.0 - eps, z, x + 1.125, y + 1.0 + eps, z + 1.0,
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
            if (dist >= 0) {
                // 16x2 DOWNWARD panel takes precedence over 16x4 REACHAROUND panel at same edge
                if (closest == null || dist < closestDist - 0.001 ||
                   (Math.abs(dist - closestDist) <= 0.001 && panel.type == Hitpanel.Type.DOWNWARD_16X2)) {
                    closestDist = dist;
                    closest = panel;
                }
            }
        }

        return closest;
    }
}
