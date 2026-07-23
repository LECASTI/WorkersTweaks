package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import org.joml.Vector3d;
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

        Vector3d viewVec = new Vector3d(
            mc.activeCamera.getViewVector(1.0f).x(),
            mc.activeCamera.getViewVector(1.0f).y(),
            mc.activeCamera.getViewVector(1.0f).z()
        );

        // Determine the single primary camera-facing direction (1 of 6 sectors)
        Side primaryFacingSide = getPrimaryFacingSide(viewVec);

        // Scan blocks in radius
        for (int x = playerX - scanRadius; x <= playerX + scanRadius; x++) {
            for (int y = playerY - scanRadius; y <= playerY + scanRadius; y++) {
                for (int z = playerZ - scanRadius; z <= playerZ + scanRadius; z++) {
                    if (!world.isAirBlock(x, y, z) && world.isBlockNormalCube(x, y, z)) {
                        generatePanelsForBlock(world, x, y, z, primaryFacingSide);
                    }
                }
            }
        }
    }

    private static Side getPrimaryFacingSide(Vector3d viewVec) {
        double vx = viewVec.x();
        double vy = viewVec.y();
        double vz = viewVec.z();

        if (vy < -0.707) {
            return Side.TOP; // Looking down at top faces
        } else if (vy > 0.707) {
            return Side.BOTTOM; // Looking up at bottom faces
        } else if (Math.abs(vx) > Math.abs(vz)) {
            return vx < 0 ? Side.EAST : Side.WEST;
        } else {
            return vz < 0 ? Side.SOUTH : Side.NORTH;
        }
    }

    private static void generatePanelsForBlock(World world, int x, int y, int z, Side primarySide) {
        double eps = 0.01;

        // ------------------------------------------------------------------------
        // Only generate 16x4 cyan panels on the single primary camera-facing side
        // ------------------------------------------------------------------------

        if (primarySide == Side.NORTH && world.isAirBlock(x, y, z - 1)) {
            // Top edge
            if (world.isAirBlock(x, y + 1, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0, z - eps, x + 1.0, y + 1.25, z + eps, x, y, z, x, y + 1, z - 1, Side.NORTH));
            }
            // Bottom edge
            if (world.isAirBlock(x, y - 1, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - 0.25, z - eps, x + 1.0, y, z + eps, x, y, z, x, y - 1, z - 1, Side.NORTH));
            }
            // Left edge
            if (world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - 0.25, y, z - eps, x, y + 1.0, z + eps, x, y, z, x - 1, y, z - 1, Side.NORTH));
            }
            // Right edge
            if (world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y, z - eps, x + 1.25, y + 1.0, z + eps, x, y, z, x + 1, y, z - 1, Side.NORTH));
            }
        } else if (primarySide == Side.SOUTH && world.isAirBlock(x, y, z + 1)) {
            // Top edge
            if (world.isAirBlock(x, y + 1, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0, z + 1.0 - eps, x + 1.0, y + 1.25, z + 1.0 + eps, x, y, z, x, y + 1, z + 1, Side.SOUTH));
            }
            // Bottom edge
            if (world.isAirBlock(x, y - 1, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - 0.25, z + 1.0 - eps, x + 1.0, y, z + 1.0 + eps, x, y, z, x, y - 1, z + 1, Side.SOUTH));
            }
            // Left edge
            if (world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - 0.25, y, z + 1.0 - eps, x, y + 1.0, z + 1.0 + eps, x, y, z, x - 1, y, z + 1, Side.SOUTH));
            }
            // Right edge
            if (world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y, z + 1.0 - eps, x + 1.25, y + 1.0, z + 1.0 + eps, x, y, z, x + 1, y, z + 1, Side.SOUTH));
            }
        } else if (primarySide == Side.WEST && world.isAirBlock(x - 1, y, z)) {
            // Top edge
            if (world.isAirBlock(x - 1, y + 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y + 1.0, z, x + eps, y + 1.25, z + 1.0, x, y, z, x - 1, y + 1, z, Side.WEST));
            }
            // Bottom edge
            if (world.isAirBlock(x - 1, y - 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y - 0.25, z, x + eps, y, z + 1.0, x, y, z, x - 1, y - 1, z, Side.WEST));
            }
            // Left edge
            if (world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y, z - 0.25, x + eps, y + 1.0, z, x, y, z, x - 1, y, z - 1, Side.WEST));
            }
            // Right edge
            if (world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y, z + 1.0, x + eps, y + 1.0, z + 1.25, x, y, z, x - 1, y, z + 1, Side.WEST));
            }
        } else if (primarySide == Side.EAST && world.isAirBlock(x + 1, y, z)) {
            // Top edge
            if (world.isAirBlock(x + 1, y + 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y + 1.0, z, x + 1.0 + eps, y + 1.25, z + 1.0, x, y, z, x + 1, y + 1, z, Side.EAST));
            }
            // Bottom edge
            if (world.isAirBlock(x + 1, y - 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y - 0.25, z, x + 1.0 + eps, y, z + 1.0, x, y, z, x + 1, y - 1, z, Side.EAST));
            }
            // Left edge
            if (world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y, z - 0.25, x + 1.0 + eps, y + 1.0, z, x, y, z, x + 1, y, z - 1, Side.EAST));
            }
            // Right edge
            if (world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y, z + 1.0, x + 1.0 + eps, y + 1.0, z + 1.25, x, y, z, x + 1, y, z + 1, Side.EAST));
            }
        } else if (primarySide == Side.TOP && world.isAirBlock(x, y + 1, z)) {
            // Top-North edge
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z - 0.25, x + 1.0, y + 1.0 + eps, z, x, y, z, x, y + 1, z - 1, Side.TOP));
            }
            // Top-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z + 1.0, x + 1.0, y + 1.0 + eps, z + 1.25, x, y, z, x, y + 1, z + 1, Side.TOP));
            }
            // Top-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - 0.25, y + 1.0 - eps, z, x, y + 1.0 + eps, z + 1.0, x, y, z, x - 1, y + 1, z, Side.TOP));
            }
            // Top-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y + 1.0 - eps, z, x + 1.25, y + 1.0 + eps, z + 1.0, x, y, z, x + 1, y + 1, z, Side.TOP));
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
