package workerstweaks;

import com.mojang.brigadier.arguments.ArgumentTypeInteger;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.util.GameStartEntrypoint;
import workerstweaks.gui.IHudIngame;
import workerstweaks.reacharound.Hitpanel;
import workerstweaks.reacharound.HitpanelManager;

public class WorkersTweaksMod implements ModInitializer, GameStartEntrypoint {
	public static final Logger LOGGER = LoggerFactory.getLogger("workerstweaks");
	public static final String MOD_ID = HalpLibe.registerMod("workerstweaks", true);

	// Reacharound option
	public static OptionBoolean optionReacharound = new OptionBoolean("option.workerstweaks.reacharound", true);

	public static Hitpanel currentTargetedPanel = null;

	@Override
	public void onInitialize() {
		LOGGER.info("WorkersTweaks initialized on branch approach-panels.");

		// Register Brigadier client commands for /wt and /workerstweaks in BTA CommandManager
		CommandManager.registerCommand(dispatcher -> {
			ArgumentBuilderLiteral<CommandSource> wt = ArgumentBuilderLiteral.<CommandSource>literal("wt")
				.then(ArgumentBuilderLiteral.<CommandSource>literal("debug")
					.executes(ctx -> {
						HitpanelManager.debugMode = !HitpanelManager.debugMode;
						ctx.getSource().sendMessage("[WorkersTweaks] Hitpanel debug rendering: " + (HitpanelManager.debugMode ? "ENABLED" : "DISABLED"));
						return 1;
					})
				)
				.then(ArgumentBuilderLiteral.<CommandSource>literal("radius")
					.then(ArgumentBuilderRequired.<CommandSource, Integer>argument("value", ArgumentTypeInteger.integer(1, 16))
						.executes(ctx -> {
							int val = ArgumentTypeInteger.getInteger(ctx, "value");
							HitpanelManager.scanRadius = val;
							ctx.getSource().sendMessage("[WorkersTweaks] Scan radius set to: " + val);
							return 1;
						})
					)
				)
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reacharound")
					.executes(ctx -> {
						optionReacharound.value = !optionReacharound.value;
						ctx.getSource().sendMessage("[WorkersTweaks] Reacharound feature: " + (optionReacharound.value ? "ENABLED" : "DISABLED"));
						return 1;
					})
				);

			dispatcher.register(wt);

			ArgumentBuilderLiteral<CommandSource> workerstweaks = ArgumentBuilderLiteral.<CommandSource>literal("workerstweaks")
				.redirect(dispatcher.register(wt));
			dispatcher.register(workerstweaks);
		});
	}

	@Override
	public void beforeGameStart() {
	}

	@Override
	public void afterGameStart() {
	}

	public static void onClientTick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null || mc.activeCamera == null) return;

		// 1. KILL BTA native easy bridge (force canBridge = false regardless of BTA settings)
		mc.canBridge = false;

		// 2. Scan and update active 16x4 hitpanels around player
		HitpanelManager.updatePanels(mc);

		// 3. Perform raycast from camera against active hitpanels
		if (optionReacharound.value) {
			Vector3d eyePos = new Vector3d(
				mc.activeCamera.getX(1.0f),
				mc.activeCamera.getY(1.0f),
				mc.activeCamera.getZ(1.0f)
			);

			Vector3d viewVec = new Vector3d(
				mc.activeCamera.getViewVector(1.0f).x(),
				mc.activeCamera.getViewVector(1.0f).y(),
				mc.activeCamera.getViewVector(1.0f).z()
			);

			double reachDistance = 5.0;
			currentTargetedPanel = HitpanelManager.findTargetHitpanel(eyePos, viewVec, reachDistance);
		} else {
			currentTargetedPanel = null;
		}
	}

	public static void handleRightClick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null || mc.hudIngame == null || currentTargetedPanel == null) return;

		float pitch = mc.thePlayer.xRot;

		if (pitch >= 80.0f) {
			// Pitch >= 80 deg (looking down): Downward bridging
			int downY = currentTargetedPanel.parentY - 1;
			((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("DEBUG 2: Downward Bridging (Pitch >= 80°)", false);
			LOGGER.info("DEBUG 2: Right-clicked panel for Downward Bridging at (" + currentTargetedPanel.targetX + ", " + downY + ", " + currentTargetedPanel.targetZ + ")");
		} else {
			// Pitch < 80 deg: Reacharound bridging
			((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("DEBUG 1: Reacharound Bridging", false);
			LOGGER.info("DEBUG 1: Right-clicked panel for Reacharound Bridging at (" + currentTargetedPanel.targetX + ", " + currentTargetedPanel.targetY + ", " + currentTargetedPanel.targetZ + ")");
		}
	}
}
