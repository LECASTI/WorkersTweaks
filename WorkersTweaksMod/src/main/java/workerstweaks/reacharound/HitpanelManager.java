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
        // Side Faces (16x4 Cyan panels on exposed side faces facing camera)
        // ------------------------------------------------------------------------

        // North (-Z) face exposed to air & facing camera
        if (dirZ < 0 && world.isAirBlock(x, y, z - 1)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x, y, z - 0.25 - eps, x + 1.0, y + 0.25, z - 0.25 + eps,
                x, y, z, x, y, z - 1, Side.NORTH
            ));
        }

        // South (+Z) face exposed to air & facing camera
        if (dirZ > 0 && world.isAirBlock(x, y, z + 1)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x, y, z + 1.25 - eps, x + 1.0, y + 0.25, z + 1.25 + eps,
                x, y, z, x, y, z + 1, Side.SOUTH
            ));
        }

        // West (-X) face exposed to air & facing camera
        if (dirX < 0 && world.isAirBlock(x - 1, y, z)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x - 0.25 - eps, y, z, x - 0.25 + eps, y + 0.25, z + 1.0,
                x, y, z, x - 1, y, z, Side.WEST
            ));
        }

        // East (+X) face exposed to air & facing camera
        if (dirX > 0 && world.isAirBlock(x + 1, y, z)) {
            activePanels.add(new Hitpanel(
                Hitpanel.Type.REACHAROUND_16X4,
                x + 1.25 - eps, y, z, x + 1.25 + eps, y + 0.25, z + 1.0,
                x, y, z, x + 1, y, z, Side.EAST
            ));
        }

        // ------------------------------------------------------------------------
        // Top Face (Upward facing face): MUST HAVE BOTH 16x4 Cyan AND 16x2 Magenta
        // ------------------------------------------------------------------------
        if (dirY > 0 && world.isAirBlock(x, y + 1, z)) {
            // Top-North edge (adjacent to air at z-1)
            if (world.isAirBlock(x, y, z - 1)) {
                // 16x4 Cyan Panel extending UPWARD
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0, z - 0.05 - eps, x + 1.0, y + 1.25, z - 0.05 + eps,
                    x, y, z, x, y, z - 1, Side.TOP
                ));
                // 16x2 Magenta Panel extending UPWARD
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 1.0, z - 0.08 - eps, x + 1.0, y + 1.125, z - 0.08 + eps,
                    x, y, z, x, y - 1, z - 1, Side.TOP
                ));
            }

            // Top-South edge
            if (world.isAirBlock(x, y, z + 1)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x, y + 1.0, z + 1.05 - eps, x + 1.0, y + 1.25, z + 1.05 + eps,
                    x, y, z, x, y, z + 1, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x, y + 1.0, z + 1.08 - eps, x + 1.0, y + 1.125, z + 1.08 + eps,
                    x, y, z, x, y - 1, z + 1, Side.TOP
                ));
            }

            // Top-West edge
            if (world.isAirBlock(x - 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x - 0.05 - eps, y + 1.0, z, x - 0.05 + eps, y + 1.25, z + 1.0,
                    x, y, z, x - 1, y, z, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x - 0.08 - eps, y + 1.0, z, x - 0.08 + eps, y + 1.125, z + 1.0,
                    x, y, z, x - 1, y - 1, z, Side.TOP
                ));
            }

            // Top-East edge
            if (world.isAirBlock(x + 1, y, z)) {
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.REACHAROUND_16X4,
                    x + 1.05 - eps, y + 1.0, z, x + 1.05 + eps, y + 1.25, z + 1.0,
                    x, y, z, x + 1, y, z, Side.TOP
                ));
                activePanels.add(new Hitpanel(
                    Hitpanel.Type.DOWNWARD_16X2,
                    x + 1.08 - eps, y + 1.0, z, x + 1.08 + eps, y + 1.125, z + 1.0,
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
