package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HitpanelManager {

    public static boolean debugMode = true;
    public static int scanRadius = 4;
    public static float pitchThreshold = 80.0f;
    public static float overlapAngle = 40.0f;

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

        // Get candidate facing sides with 3D vector overlap across ALL 6 direction junctions
        Set<Side> candidateSides = getCandidateFacingSides(viewVec);

        // Scan blocks in radius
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

    private static Set<Side> getCandidateFacingSides(Vector3d viewVec) {
        Set<Side> sides = new HashSet<>();
        double vx = viewVec.x();
        double vy = viewVec.y();
        double vz = viewVec.z();

        double threshold = 0.35; // Vector component overlap threshold

        // Vertical components
        if (vy < -threshold) sides.add(Side.TOP);     // Looking down at top faces
        if (vy > threshold)  sides.add(Side.BOTTOM);  // Looking up at bottom faces

        // Horizontal X components
        if (vx < -threshold) sides.add(Side.EAST);    // Looking West -> East block face
        if (vx > threshold)  sides.add(Side.WEST);    // Looking East -> West block face

        // Horizontal Z components
        if (vz < -threshold) sides.add(Side.SOUTH);   // Looking North -> South block face
        if (vz > threshold)  sides.add(Side.NORTH);   // Looking South -> North block face

        if (sides.isEmpty()) {
            sides.add(Side.TOP);
        }

        return sides;
    }

    private static void generatePanelsForBlock(World world, int x, int y, int z, Set<Side> candidateSides) {
        double eps = 0.01;

        // ------------------------------------------------------------------------
        // 1. North (-Z) Face (Plane at Z = z)
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.NORTH) && world.isAirBlock(x, y, z - 1)) {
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
        }

        // ------------------------------------------------------------------------
        // 2. South (+Z) Face (Plane at Z = z + 1)
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.SOUTH) && world.isAirBlock(x, y, z + 1)) {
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
        }

        // ------------------------------------------------------------------------
        // 3. West (-X) Face (Plane at X = x)
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.WEST) && world.isAirBlock(x - 1, y, z)) {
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
        }

        // ------------------------------------------------------------------------
        // 4. East (+X) Face (Plane at X = x + 1)
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.EAST) && world.isAirBlock(x + 1, y, z)) {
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
        }

        // ------------------------------------------------------------------------
        // 5. Top Face (+Y) (Plane at Y = y + 1)
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.TOP) && world.isAirBlock(x, y + 1, z)) {
            // Top-North edge
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z - 0.25, x + 1.0, y + 1.0 + eps, z, x, y, z, x, y, z - 1, Side.TOP));
            }
            // Top-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y + 1.0 - eps, z + 1.0, x + 1.0, y + 1.0 + eps, z + 1.25, x, y, z, x, y, z + 1, Side.TOP));
            }
            // Top-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - 0.25, y + 1.0 - eps, z, x, y + 1.0 + eps, z + 1.0, x, y, z, x - 1, y, z, Side.TOP));
            }
            // Top-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y + 1.0 - eps, z, x + 1.25, y + 1.0 + eps, z + 1.0, x, y, z, x + 1, y, z, Side.TOP));
            }
        }

        // ------------------------------------------------------------------------
        // 6. Bottom Face (-Y) (Plane at Y = y) - Ceiling blocks when looking up
        // ------------------------------------------------------------------------
        if (candidateSides.contains(Side.BOTTOM) && world.isAirBlock(x, y - 1, z)) {
            // Bottom-North edge
            if (world.isAirBlock(x, y, z - 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - eps, z - 0.25, x + 1.0, y + eps, z, x, y, z, x, y, z - 1, Side.BOTTOM));
            }
            // Bottom-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x, y - eps, z + 1.0, x + 1.0, y + eps, z + 1.25, x, y, z, x, y, z + 1, Side.BOTTOM));
            }
            // Bottom-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x - 0.25, y - eps, z, x, y + eps, z + 1.0, x, y, z, x - 1, y, z, Side.BOTTOM));
            }
            // Bottom-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(Hitpanel.Type.REACHAROUND_16X4, x + 1.0, y - eps, z, x + 1.25, y + eps, z + 1.0, x, y, z, x + 1, y, z, Side.BOTTOM));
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
