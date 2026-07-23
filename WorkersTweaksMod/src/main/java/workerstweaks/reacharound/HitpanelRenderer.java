package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.camera.ICamera;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class HitpanelRenderer {

    public static void renderPanels(Minecraft mc, float partialTicks, Hitpanel targetedPanel) {
        if (!HitpanelManager.debugMode || mc == null || mc.activeCamera == null) {
            return;
        }

        List<Hitpanel> panels = HitpanelManager.getActivePanels();
        if (panels.isEmpty()) {
            return;
        }

        ICamera camera = mc.activeCamera;
        double camX = camera.getX(partialTicks);
        double camY = camera.getY(partialTicks);
        double camZ = camera.getZ(partialTicks);

        GL11.glPushMatrix();
        GL11.glTranslated(-camX, -camY, -camZ);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(false);

        for (Hitpanel panel : panels) {
            boolean isTargeted = (panel == targetedPanel);

            if (panel.type == Hitpanel.Type.REACHAROUND_16X4) {
                // Cyan for 16x4 reacharound panels (0.7 opacity or 0.9 if targeted)
                float alpha = isTargeted ? 0.95f : 0.7f;
                GL11.glColor4f(0.0f, 1.0f, 1.0f, alpha);
            } else {
                // Magenta for 16x2 downward panels (0.7 opacity or 0.9 if targeted)
                float alpha = isTargeted ? 0.95f : 0.7f;
                GL11.glColor4f(1.0f, 0.0f, 1.0f, alpha);
            }

            renderBox(panel.minX, panel.minY, panel.minZ, panel.maxX, panel.maxY, panel.maxZ);
        }

        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private static void renderBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        GL11.glBegin(GL11.GL_QUADS);

        // Front (minZ)
        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(minX, maxY, minZ);

        // Back (maxZ)
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(maxX, minY, maxZ);

        // Top (maxY)
        GL11.glVertex3d(minX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, minZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(minX, maxY, maxZ);

        // Bottom (minY)
        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(minX, minY, maxZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, minY, minZ);

        // Left (minX)
        GL11.glVertex3d(minX, minY, minZ);
        GL11.glVertex3d(minX, maxY, minZ);
        GL11.glVertex3d(minX, maxY, maxZ);
        GL11.glVertex3d(minX, minY, maxZ);

        // Right (maxX)
        GL11.glVertex3d(maxX, minY, minZ);
        GL11.glVertex3d(maxX, minY, maxZ);
        GL11.glVertex3d(maxX, maxY, maxZ);
        GL11.glVertex3d(maxX, maxY, minZ);

        GL11.glEnd();
    }
}
