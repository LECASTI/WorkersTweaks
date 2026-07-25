package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import workerstweaks.helper.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages active reacharound 3D hitpanels around the player.
 * Performs raycasting, candidate side filtering with 3D overlap angle tolerance,
 * and maintains configurable parameters (pitch threshold, scan radius, panel extent).
 */
public class HitpanelManager {

    /** Toggle rendering 3D bounding boxes around candidate hitpanels */
    public static boolean debugMode = false;

    /** Radius in blocks around player to scan for solid blocks and attach hitpanels */
    public static int scanRadius = 4;

    /** Downward pitch threshold (in degrees). When pitch >= pitchThreshold (e.g. 85.0°), target Y drops to parentY - 1 */
    public static float pitchThreshold = 85.0f;

    /** Overlap angle tolerance in degrees for candidate side selection at block corners */
    public static float overlapAngle = 2.0f;

    /** Hitpanel reach extent size in blocks (default 0.50 blocks = 16x8 relative pixels) */
    public static float panelExtent = 0.50f;

    private static final List<Hitpanel> activePanels = new ArrayList<>();

    public static List<Hitpanel> getActivePanels() {
        return activePanels;
    }

    public static void resetDefaults() {
        debugMode = false;
        scanRadius = 4;
        pitchThreshold = 85.0f;
        overlapAngle = 2.0f;
        panelExtent = 0.50f;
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

        Vec3d viewVec = new Vec3d(
            mc.activeCamera.getViewVector(1.0f).x(),
            mc.activeCamera.getViewVector(1.0f).y(),
            mc.activeCamera.getViewVector(1.0f).z()
        );

        Set<Side> candidateSides = getCandidateFacingSides(viewVec);

        for (int x = playerX - scanRadius; x <= playerX + scanRadius; x++) {
            for (int y = playerY - scanRadius; y <= playerY + scanRadius; y++) {
                for (int z = playerZ - scanRadius; z <= playerZ + scanRadius; z++) {
                    if (!world.isAirBlock(x, y, z) && world.isBlockNormalCube(x, y, z)) {
                        generatePanelsForBlock(world, x, y, z, candidateSides);
                    }
                }
            }
        }
    }

    private static Set<Side> getCandidateFacingSides(Vec3d viewVec) {
        Set<Side> sides = new HashSet<>();
        double vx = viewVec.x();
        double vy = viewVec.y();
        double vz = viewVec.z();

        double absX = Math.abs(vx);
        double absY = Math.abs(vy);
        double absZ = Math.abs(vz);

        double maxComp = Math.max(absX, Math.max(absY, absZ));
        double tol = (overlapAngle / 90.0);

        if (vy < 0 && (maxComp - absY <= tol)) sides.add(Side.TOP);
        if (vy > 0 && (maxComp - absY <= tol)) sides.add(Side.BOTTOM);

        if (vx < 0 && (maxComp - absX <= tol)) sides.add(Side.EAST);
        if (vx > 0 && (maxComp - absX <= tol)) sides.add(Side.WEST);

        if (vz < 0 && (maxComp - absZ <= tol)) sides.add(Side.SOUTH);
        if (vz > 0 && (maxComp - absZ <= tol)) sides.add(Side.NORTH);

        if (sides.isEmpty()) {
            sides.add(Side.TOP);
        }

        return sides;
    }

    private static void generatePanelsForBlock(World world, int x, int y, int z, Set<Side> candidateSides) {
        double eps = 0.01;
        double panelExtent = HitpanelManager.panelExtent; // Configurable panel reach size

        // North (-Z) Face
        if (candidateSides.contains(Side.NORTH) && world.isAirBlock(x, y, z - 1)) {
            if (world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 1, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0, z - eps, x + 1.0, y + 1.0 + panelExtent, z + eps, x, y, z, x, y + 1, z, Side.NORTH));
            }
            if (world.isAirBlock(x, y - 1, z) && world.isAirBlock(x, y - 1, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - panelExtent, z - eps, x + 1.0, y, z + eps, x, y, z, x, y - 1, z, Side.NORTH));
            }
            if (world.isAirBlock(x - 1, y, z) && world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - panelExtent, y, z - eps, x, y + 1.0, z + eps, x, y, z, x - 1, y, z, Side.NORTH));
            }
            if (world.isAirBlock(x + 1, y, z) && world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y, z - eps, x + 1.0 + panelExtent, y + 1.0, z + eps, x, y, z, x + 1, y, z, Side.NORTH));
            }
        }

        // South (+Z) Face
        if (candidateSides.contains(Side.SOUTH) && world.isAirBlock(x, y, z + 1)) {
            if (world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 1, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0, z + 1.0 - eps, x + 1.0, y + 1.0 + panelExtent, z + 1.0 + eps, x, y, z, x, y + 1, z, Side.SOUTH));
            }
            if (world.isAirBlock(x, y - 1, z) && world.isAirBlock(x, y - 1, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - panelExtent, z + 1.0 - eps, x + 1.0, y, z + 1.0 + eps, x, y, z, x, y - 1, z, Side.SOUTH));
            }
            if (world.isAirBlock(x - 1, y, z) && world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - panelExtent, y, z + 1.0 - eps, x, y + 1.0, z + 1.0 + eps, x, y, z, x - 1, y, z, Side.SOUTH));
            }
            if (world.isAirBlock(x + 1, y, z) && world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y, z + 1.0 - eps, x + 1.0 + panelExtent, y + 1.0, z + 1.0 + eps, x, y, z, x + 1, y, z, Side.SOUTH));
            }
        }

        // West (-X) Face
        if (candidateSides.contains(Side.WEST) && world.isAirBlock(x - 1, y, z)) {
            if (world.isAirBlock(x, y + 1, z) && world.isAirBlock(x - 1, y + 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y + 1.0, z, x + eps, y + 1.0 + panelExtent, z + 1.0, x, y, z, x, y + 1, z, Side.WEST));
            }
            if (world.isAirBlock(x, y - 1, z) && world.isAirBlock(x - 1, y - 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y - panelExtent, z, x + eps, y, z + 1.0, x, y, z, x, y - 1, z, Side.WEST));
            }
            if (world.isAirBlock(x, y, z - 1) && world.isAirBlock(x - 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y, z - panelExtent, x + eps, y + 1.0, z, x, y, z, x, y, z - 1, Side.WEST));
            }
            if (world.isAirBlock(x, y, z + 1) && world.isAirBlock(x - 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - eps, y, z + 1.0, x + eps, y + 1.0, z + 1.0 + panelExtent, x, y, z, x, y, z + 1, Side.WEST));
            }
        }

        // East (+X) Face
        if (candidateSides.contains(Side.EAST) && world.isAirBlock(x + 1, y, z)) {
            if (world.isAirBlock(x, y + 1, z) && world.isAirBlock(x + 1, y + 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y + 1.0, z, x + 1.0 + eps, y + 1.0 + panelExtent, z + 1.0, x, y, z, x, y + 1, z, Side.EAST));
            }
            if (world.isAirBlock(x, y - 1, z) && world.isAirBlock(x + 1, y - 1, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y - panelExtent, z, x + 1.0 + eps, y, z + 1.0, x, y, z, x, y - 1, z, Side.EAST));
            }
            if (world.isAirBlock(x, y, z - 1) && world.isAirBlock(x + 1, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y, z - panelExtent, x + 1.0 + eps, y + 1.0, z, x, y, z, x, y, z - 1, Side.EAST));
            }
            if (world.isAirBlock(x, y, z + 1) && world.isAirBlock(x + 1, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0 - eps, y, z + 1.0, x + 1.0 + eps, y + 1.0, z + 1.0 + panelExtent, x, y, z, x, y, z + 1, Side.EAST));
            }
        }

        // Top Face (+Y)
        if (candidateSides.contains(Side.TOP) && world.isAirBlock(x, y + 1, z)) {
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z - panelExtent, x + 1.0, y + 1.0 + eps, z, x, y, z, x, y, z - 1, Side.TOP));
            }
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z + 1.0, x + 1.0, y + 1.0 + eps, z + 1.0 + panelExtent, x, y, z, x, y, z + 1, Side.TOP));
            }
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - panelExtent, y + 1.0 - eps, z, x, y + 1.0 + eps, z + 1.0, x, y, z, x - 1, y, z, Side.TOP));
            }
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y + 1.0 - eps, z, x + 1.0 + panelExtent, y + 1.0 + eps, z + 1.0, x, y, z, x + 1, y, z, Side.TOP));
            }
        }

        // Bottom Face (-Y)
        if (candidateSides.contains(Side.BOTTOM) && world.isAirBlock(x, y - 1, z)) {
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - eps, z - panelExtent, x + 1.0, y + eps, z, x, y, z, x, y, z - 1, Side.BOTTOM));
            }
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - eps, z + 1.0, x + 1.0, y + eps, z + 1.0 + panelExtent, x, y, z, x, y, z + 1, Side.BOTTOM));
            }
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - panelExtent, y - eps, z, x, y + eps, z + 1.0, x, y, z, x - 1, y, z, Side.BOTTOM));
            }
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y - eps, z, x + 1.0 + panelExtent, y + eps, z + 1.0, x, y, z, x + 1, y, z, Side.BOTTOM));
            }
        }
    }

    public static Hitpanel findTargetHitpanel(Vec3d origin, Vec3d dir, double reach) {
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
