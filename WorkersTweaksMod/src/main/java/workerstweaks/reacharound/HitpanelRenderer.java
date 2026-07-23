package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorShader;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;

import java.util.List;

public class HitpanelRenderer {

    public static void renderPanels(Minecraft mc, float partialTicks, Hitpanel targetedPanel) {
        if (mc == null || mc.activeCamera == null) {
            return;
        }

        // 1. Draw target placement outline preview when hovering over a hitpanel
        if (targetedPanel != null && mc.renderGlobal != null && mc.thePlayer != null) {
            int targetX = targetedPanel.targetX;
            int targetY = targetedPanel.targetY;
            int targetZ = targetedPanel.targetZ;

            float pitch = mc.thePlayer.xRot;
            // Push outline down 1 layer below when hovering over top face at pitch >= 85 deg
            if (targetedPanel.side == Side.TOP && pitch >= 85.0f) {
                targetY = targetedPanel.parentY - 1;
            }

            TilePos previewPos = new TilePos(targetX, targetY, targetZ);
            mc.renderGlobal.drawTileSelectionBox(mc.activeCamera, previewPos, partialTicks);
        }

        // 2. Draw 3D translucent hitpanels when debug mode is enabled
        if (!HitpanelManager.debugMode) {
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

        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.COLOR_WORLD);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setDepthMask(false);

        TessellatorShader t = GLRenderer.getTessellator();
        t.setTranslation(-camX, -camY, -camZ);

        for (Hitpanel panel : panels) {
            boolean isTargeted = (panel == targetedPanel);
            // Cyan 0.7 alpha or 0.95 alpha when targeted
            float alpha = isTargeted ? 0.95f : 0.7f;
            GLRenderer.setColor4f(0.0f, 1.0f, 1.0f, alpha);

            renderBoxQuads(t, panel.minX, panel.minY, panel.minZ, panel.maxX, panel.maxY, panel.maxZ);
        }

        t.setTranslation(0, 0, 0);
        GLRenderer.setDepthMask(true);
        GLRenderer.popFrame();
    }

    private static void renderBoxQuads(TessellatorShader t, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        t.startDrawing(DrawMode.QUADS);

        // Front (minZ)
        t.addVertex(minX, minY, minZ);
        t.addVertex(maxX, minY, minZ);
        t.addVertex(maxX, maxY, minZ);
        t.addVertex(minX, maxY, minZ);

        // Back (maxZ)
        t.addVertex(minX, minY, maxZ);
        t.addVertex(minX, maxY, maxZ);
        t.addVertex(maxX, maxY, maxZ);
        t.addVertex(maxX, minY, maxZ);

        // Top (maxY)
        t.addVertex(minX, maxY, minZ);
        t.addVertex(maxX, maxY, minZ);
        t.addVertex(maxX, maxY, maxZ);
        t.addVertex(minX, maxY, maxZ);

        // Bottom (minY)
        t.addVertex(minX, minY, minZ);
        t.addVertex(minX, minY, maxZ);
        t.addVertex(maxX, minY, maxZ);
        t.addVertex(maxX, minY, minZ);

        // Left (minX)
        t.addVertex(minX, minY, minZ);
        t.addVertex(minX, maxY, minZ);
        t.addVertex(minX, maxY, maxZ);
        t.addVertex(minX, minY, maxZ);

        // Right (maxX)
        t.addVertex(maxX, minY, minZ);
        t.addVertex(maxX, minY, maxZ);
        t.addVertex(maxX, maxY, maxZ);
        t.addVertex(maxX, maxY, minZ);

        t.draw();
    }
}
