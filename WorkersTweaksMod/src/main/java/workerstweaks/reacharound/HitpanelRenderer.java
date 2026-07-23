package workerstweaks.reacharound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorShader;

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

        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.COLOR_WORLD);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setDepthMask(false);

        TessellatorShader t = GLRenderer.getTessellator();
        t.setTranslation(-camX, -camY, -camZ);

        for (Hitpanel panel : panels) {
            boolean isTargeted = (panel == targetedPanel);

            if (panel.type == Hitpanel.Type.REACHAROUND_16X4) {
                // Cyan for 16x4 reacharound panels (0.7 opacity or 0.95 if targeted)
                float alpha = isTargeted ? 0.95f : 0.7f;
                GLRenderer.setColor4f(0.0f, 1.0f, 1.0f, alpha);
            } else {
                // Magenta for 16x2 downward panels (0.7 opacity or 0.95 if targeted)
                float alpha = isTargeted ? 0.95f : 0.7f;
                GLRenderer.setColor4f(1.0f, 0.0f, 1.0f, alpha);
            }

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
