package workerstweaks;

import com.mojang.brigadier.arguments.ArgumentTypeFloat;
import com.mojang.brigadier.arguments.ArgumentTypeInteger;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.pos.TilePos;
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
	private static TilePos lastPlacedTilePos = null;

	@Override
	public void onInitialize() {
		LOGGER.info("WorkersTweaks initialized on branch approach-panels.");

		CommandManager.registerCommand(dispatcher -> {
			ArgumentBuilderLiteral<CommandSource> resetCmd = ArgumentBuilderLiteral.<CommandSource>literal("reset")
				.executes(ctx -> {
					HitpanelManager.resetDefaults();
					optionReacharound.value = true;
					ctx.getSource().sendMessage("§e[WorkersTweaks] §aAll configuration parameters reset to default values.");
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> debugCmd = ArgumentBuilderLiteral.<CommandSource>literal("debug")
				.executes(ctx -> {
					HitpanelManager.debugMode = !HitpanelManager.debugMode;
					ctx.getSource().sendMessage("§e[WorkersTweaks] §7Hitpanel debug rendering: " + (HitpanelManager.debugMode ? "§aENABLED" : "§cDISABLED"));
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> radiusCmd = ArgumentBuilderLiteral.<CommandSource>literal("radius")
				.executes(ctx -> {
					ctx.getSource().sendMessage("§e[WorkersTweaks] §7Current scan radius: §a" + HitpanelManager.scanRadius + " blocks");
					return 1;
				})
				.then(ArgumentBuilderRequired.<CommandSource, Integer>argument("value", ArgumentTypeInteger.integer(1, 16))
					.executes(ctx -> {
						int val = ArgumentTypeInteger.getInteger(ctx, "value");
						HitpanelManager.scanRadius = val;
						ctx.getSource().sendMessage("§e[WorkersTweaks] §7Scan radius set to: §a" + val + " blocks");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> pitchCmd = ArgumentBuilderLiteral.<CommandSource>literal("pitch")
				.executes(ctx -> {
					ctx.getSource().sendMessage("§e[WorkersTweaks] §7Current downward pitch threshold: §a" + HitpanelManager.pitchThreshold + "°");
					return 1;
				})
				.then(ArgumentBuilderRequired.<CommandSource, Float>argument("angle", ArgumentTypeFloat.floatArg(0.0f, 90.0f))
					.executes(ctx -> {
						float val = ArgumentTypeFloat.getFloat(ctx, "angle");
						HitpanelManager.pitchThreshold = val;
						ctx.getSource().sendMessage("§e[WorkersTweaks] §7Downward pitch threshold set to: §a" + val + "°");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> overlapCmd = ArgumentBuilderLiteral.<CommandSource>literal("overlap")
				.executes(ctx -> {
					ctx.getSource().sendMessage("§e[WorkersTweaks] §7Current overlap tolerance: §a" + HitpanelManager.overlapAngle + "°");
					return 1;
				})
				.then(ArgumentBuilderRequired.<CommandSource, Float>argument("angle", ArgumentTypeFloat.floatArg(0.0f, 90.0f))
					.executes(ctx -> {
						float val = ArgumentTypeFloat.getFloat(ctx, "angle");
						HitpanelManager.overlapAngle = val;
						ctx.getSource().sendMessage("§e[WorkersTweaks] §7Face overlap tolerance set to: §a" + val + "°");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> reacharoundCmd = ArgumentBuilderLiteral.<CommandSource>literal("reacharound")
				.executes(ctx -> {
					optionReacharound.value = !optionReacharound.value;
					ctx.getSource().sendMessage("§e[WorkersTweaks] §7Reacharound feature: " + (optionReacharound.value ? "§aENABLED" : "§cDISABLED"));
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> helpCmd = ArgumentBuilderLiteral.<CommandSource>literal("help")
				.executes(ctx -> {
					printHelp(ctx.getSource());
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> wt = ArgumentBuilderLiteral.<CommandSource>literal("wt")
				.executes(ctx -> {
					printHelp(ctx.getSource());
					return 1;
				})
				.then(resetCmd)
				.then(debugCmd)
				.then(radiusCmd)
				.then(pitchCmd)
				.then(overlapCmd)
				.then(reacharoundCmd)
				.then(helpCmd);

			dispatcher.register(wt);

			dispatcher.register(ArgumentBuilderLiteral.<CommandSource>literal("helpwt").executes(ctx -> {
				printHelp(ctx.getSource());
				return 1;
			}));
		});
	}

	private static void printHelp(CommandSource source) {
		source.sendMessage("§e=== WorkersTweaks Configuration Commands ===");
		source.sendMessage("§b/wt debug §7- Toggle 3D hitpanel rendering");
		source.sendMessage("§b/wt radius [1-16|reset] §7- View/Set scan radius (current: §a" + HitpanelManager.scanRadius + "§7)");
		source.sendMessage("§b/wt pitch [0-90|reset] §7- View/Set downward pitch threshold (current: §a" + HitpanelManager.pitchThreshold + "°§7)");
		source.sendMessage("§b/wt overlap [0-90|reset] §7- View/Set face overlap tolerance (current: §a" + HitpanelManager.overlapAngle + "°§7)");
		source.sendMessage("§b/wt reacharound §7- Toggle reacharound feature");
		source.sendMessage("§b/wt reset §7- Reset all settings to defaults");
		source.sendMessage("§b/helpwt §7- Display this help menu");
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

		// 2. Scan and update active hitpanels around player
		HitpanelManager.updatePanels(mc);

		// 3. Perform raycast against hitpanels ONLY if player is facing/targeting air (not a solid tile)
		boolean isTargetingSolidBlock = (mc.objectMouseOver instanceof HitResult.Tile);

		if (optionReacharound.value && !isTargetingSolidBlock) {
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

		// CONTINUOUS AUTO-BRIDGING: When holding interact (right-click) over hitpanel while walking
		if (currentTargetedPanel != null && GameSettings.KEY_INTERACT.isPressed()) {
			float pitch = mc.thePlayer.xRot;
			int tX = currentTargetedPanel.targetX;
			int tY = currentTargetedPanel.targetY;
			int tZ = currentTargetedPanel.targetZ;
			if (currentTargetedPanel.side == net.minecraft.core.util.helper.Side.TOP && pitch >= HitpanelManager.pitchThreshold) {
				tY = currentTargetedPanel.parentY - 1;
			}

			TilePos currentTile = new TilePos(tX, tY, tZ);
			if (lastPlacedTilePos == null || !lastPlacedTilePos.equals(currentTile)) {
				handleRightClick();
			}
		}
	}

	public static void handleRightClick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null || mc.hudIngame == null || currentTargetedPanel == null) return;

		float pitch = mc.thePlayer.xRot;
		int targetX = currentTargetedPanel.targetX;
		int targetY = currentTargetedPanel.targetY;
		int targetZ = currentTargetedPanel.targetZ;

		boolean isDownward = false;
		if (currentTargetedPanel.side == net.minecraft.core.util.helper.Side.TOP && pitch >= HitpanelManager.pitchThreshold) {
			targetY = currentTargetedPanel.parentY - 1;
			isDownward = true;
		}

		lastPlacedTilePos = new TilePos(targetX, targetY, targetZ);

		// NATIVE BLOCK PLACEMENT: Call BTA native placeItemStackOnTile
		ItemStack heldItem = mc.thePlayer.getHeldItem();
		if (heldItem != null && mc.playerController != null) {
			TilePos targetPos = new TilePos(targetX, targetY, targetZ);
			boolean success = mc.playerController.placeItemStackOnTile(
				mc.thePlayer,
				mc.currentWorld,
				heldItem,
				targetPos,
				currentTargetedPanel.side,
				0.5d,
				0.5d
			);

			if (success) {
				mc.thePlayer.swingItem();
			}
		}

		// Native rainbow smooth-changing hue splash message on top of hotbar (rainbow = true)
		if (isDownward) {
			((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("WorkersTweaks: Downward Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")", true);
			LOGGER.info("DEBUG 2: Placed block for Downward Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")");
		} else {
			((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("WorkersTweaks: Reacharound Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")", true);
			LOGGER.info("DEBUG 1: Placed block for Reacharound Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")");
		}
	}
}
