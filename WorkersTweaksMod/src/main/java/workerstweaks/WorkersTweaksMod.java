package workerstweaks;

import com.mojang.brigadier.arguments.ArgumentTypeFloat;
import com.mojang.brigadier.arguments.ArgumentTypeInteger;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;

import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.input.InputDevice;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.pos.TilePos;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.client.gui.hud.component.HudComponents;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.util.GameStartEntrypoint;
import workerstweaks.gui.IHudIngame;
import workerstweaks.gui.HudComponentReacharound;
import workerstweaks.reacharound.Hitpanel;
import workerstweaks.reacharound.HitpanelManager;

import java.io.File;

public class WorkersTweaksMod implements ModInitializer, GameStartEntrypoint {
	public static final Logger LOGGER = LoggerFactory.getLogger("workerstweaks");
	public static final String MOD_ID = HalpLibe.registerMod("workerstweaks", true);

	// Reacharound toggle option
	public static OptionBoolean optionReacharound = new OptionBoolean("option.workerstweaks.reacharound", true);

	// Reacharound toggle keybind (unbound by default)
	public static final KeyBinding KEY_TOGGLE_REACHAROUND = GameSettings.register(
			new KeyBinding("key.workerstweaks.toggle_reacharound")
	);

	private static boolean wasToggleKeyPressed = false;

	public static HudComponentReacharound HUD_REACHAROUND;

	// Game data directory (set in afterGameStart for config persistence)
	public static File mcDataDir = null;

	public static Hitpanel currentTargetedPanel = null;

	@Override
	public void onInitialize() {
		LOGGER.info("WorkersTweaks initialized on branch approach-panels.");

		CommandManager.registerCommand(dispatcher -> {
			ArgumentBuilderLiteral<CommandSource> resetCmd = ArgumentBuilderLiteral.<CommandSource>literal("reset")
				.executes(ctx -> {
					HitpanelManager.resetDefaults();
					optionReacharound.value = true;
					HudComponentReacharound.optionMonochrome.value = false;
					HudComponentReacharound.optionHideOff.value = false;
					HudComponentReacharound.optionHideAll.value = false;
					HudComponentReacharound.optionToggleMessage.value = true;
					WTConfig.save();
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.GREEN + "All configuration parameters reset to default values.");
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> debugCmd = ArgumentBuilderLiteral.<CommandSource>literal("debug")
				.executes(ctx -> {
					HitpanelManager.debugMode = !HitpanelManager.debugMode;
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hitpanel debug rendering: " + (HitpanelManager.debugMode ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> radiusCmd = ArgumentBuilderLiteral.<CommandSource>literal("radius")
				.executes(ctx -> {
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current scan radius: " + TextFormatting.BLUE + HitpanelManager.scanRadius + TextFormatting.WHITE + " blocks");
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HitpanelManager.scanRadius = 4;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Scan radius reset to default: " + TextFormatting.BLUE + "4" + TextFormatting.WHITE + " blocks");
						return 1;
					})
				)
				.then(ArgumentBuilderRequired.<CommandSource, Integer>argument("value", ArgumentTypeInteger.integer(1, 16))
					.executes(ctx -> {
						int val = ArgumentTypeInteger.getInteger(ctx, "value");
						HitpanelManager.scanRadius = val;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Scan radius set to: " + TextFormatting.BLUE + val + TextFormatting.WHITE + " blocks");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> pitchCmd = ArgumentBuilderLiteral.<CommandSource>literal("pitch")
				.executes(ctx -> {
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current downward pitch threshold: " + TextFormatting.BLUE + HitpanelManager.pitchThreshold + "°");
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HitpanelManager.pitchThreshold = 85.0f;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Downward pitch threshold reset to default: " + TextFormatting.BLUE + "85.0°");
						return 1;
					})
				)
				.then(ArgumentBuilderRequired.<CommandSource, Float>argument("angle", ArgumentTypeFloat.floatArg(0.0f, 90.0f))
					.executes(ctx -> {
						float val = ArgumentTypeFloat.getFloat(ctx, "angle");
						HitpanelManager.pitchThreshold = val;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Downward pitch threshold set to: " + TextFormatting.BLUE + val + "°");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> overlapCmd = ArgumentBuilderLiteral.<CommandSource>literal("overlap")
				.executes(ctx -> {
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current overlap tolerance: " + TextFormatting.BLUE + HitpanelManager.overlapAngle + "°");
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HitpanelManager.overlapAngle = 2.0f;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Face overlap tolerance reset to default: " + TextFormatting.BLUE + "2.0°");
						return 1;
					})
				)
				.then(ArgumentBuilderRequired.<CommandSource, Float>argument("angle", ArgumentTypeFloat.floatArg(0.0f, 90.0f))
					.executes(ctx -> {
						float val = ArgumentTypeFloat.getFloat(ctx, "angle");
						HitpanelManager.overlapAngle = val;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Face overlap tolerance set to: " + TextFormatting.BLUE + val + "°");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> reacharoundCmd = ArgumentBuilderLiteral.<CommandSource>literal("reacharound")
				.executes(ctx -> {
					optionReacharound.value = !optionReacharound.value;
					WTConfig.save();
					if (HudComponentReacharound.optionToggleMessage.value) {
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Reacharound: " + (optionReacharound.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
					}
					return 1;
				});

			ArgumentBuilderLiteral<CommandSource> sizeCmd = ArgumentBuilderLiteral.<CommandSource>literal("size")
				.executes(ctx -> {
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Current panel extent: " + TextFormatting.BLUE + HitpanelManager.panelExtent + TextFormatting.WHITE + " blocks");
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HitpanelManager.panelExtent = 0.50f;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Panel extent reset to default: " + TextFormatting.BLUE + "0.5" + TextFormatting.WHITE + " blocks");
						return 1;
					})
				)
				.then(ArgumentBuilderRequired.<CommandSource, Float>argument("size", ArgumentTypeFloat.floatArg(0.05f, 1.0f))
					.executes(ctx -> {
						float val = ArgumentTypeFloat.getFloat(ctx, "size");
						HitpanelManager.panelExtent = val;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Panel extent set to: " + TextFormatting.BLUE + val + TextFormatting.WHITE + " blocks");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> hideCmd = ArgumentBuilderLiteral.<CommandSource>literal("hide")
				.executes(ctx -> {
					HudComponentReacharound.optionHideAll.value = !HudComponentReacharound.optionHideAll.value;
					WTConfig.save();
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator label: " + (HudComponentReacharound.optionHideAll.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HudComponentReacharound.optionHideAll.value = false;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator label reset to default: " + TextFormatting.RED + "DISABLED");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> hideoffCmd = ArgumentBuilderLiteral.<CommandSource>literal("hideoff")
				.executes(ctx -> {
					HudComponentReacharound.optionHideOff.value = !HudComponentReacharound.optionHideOff.value;
					WTConfig.save();
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator when reacharound is OFF: " + (HudComponentReacharound.optionHideOff.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HudComponentReacharound.optionHideOff.value = false;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Hide indicator when reacharound is OFF reset to default: " + TextFormatting.RED + "DISABLED");
						return 1;
					})
				);

			ArgumentBuilderLiteral<CommandSource> togglemsgCmd = ArgumentBuilderLiteral.<CommandSource>literal("togglemsg")
				.executes(ctx -> {
					HudComponentReacharound.optionToggleMessage.value = !HudComponentReacharound.optionToggleMessage.value;
					WTConfig.save();
					ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Show toggle chat message: " + (HudComponentReacharound.optionToggleMessage.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
					return 1;
				})
				.then(ArgumentBuilderLiteral.<CommandSource>literal("reset")
					.executes(ctx -> {
						HudComponentReacharound.optionToggleMessage.value = true;
						WTConfig.save();
						ctx.getSource().sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Show toggle chat message reset to default: " + TextFormatting.GREEN + "ENABLED");
						return 1;
					})
				);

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
				.then(sizeCmd)
				.then(hideCmd)
				.then(hideoffCmd)
				.then(togglemsgCmd)
				.then(helpCmd);

			dispatcher.register(wt);

			dispatcher.register(ArgumentBuilderLiteral.<CommandSource>literal("helpwt").executes(ctx -> {
				printHelp(ctx.getSource());
				return 1;
			}));
		});
	}

	private static void printHelp(CommandSource source) {
		source.sendMessage(TextFormatting.PURPLE + "=== WorkersTweaks Configuration Commands ===");
		source.sendMessage(TextFormatting.BLUE + "/wt debug " + TextFormatting.WHITE + "- Toggle 3D hitpanel rendering");
		source.sendMessage(TextFormatting.BLUE + "/wt radius [1-16|reset] " + TextFormatting.WHITE + "- View/Set scan radius (current: " + TextFormatting.BLUE + HitpanelManager.scanRadius + TextFormatting.WHITE + ")");
		source.sendMessage(TextFormatting.BLUE + "/wt pitch [0-90|reset] " + TextFormatting.WHITE + "- View/Set downward pitch threshold (current: " + TextFormatting.BLUE + HitpanelManager.pitchThreshold + "°" + TextFormatting.WHITE + ")");
		source.sendMessage(TextFormatting.BLUE + "/wt overlap [0-90|reset] " + TextFormatting.WHITE + "- View/Set face overlap tolerance (current: " + TextFormatting.BLUE + HitpanelManager.overlapAngle + "°" + TextFormatting.WHITE + ")");
		source.sendMessage(TextFormatting.BLUE + "/wt size [0.05-1.0|reset] " + TextFormatting.WHITE + "- View/Set hitpanel extent in blocks (current: " + TextFormatting.BLUE + HitpanelManager.panelExtent + TextFormatting.WHITE + ")");
		source.sendMessage(TextFormatting.BLUE + "/wt reacharound " + TextFormatting.WHITE + "- Toggle reacharound feature");
		source.sendMessage(TextFormatting.BLUE + "/wt hide " + TextFormatting.WHITE + "- Toggle hiding indicator label completely");
		source.sendMessage(TextFormatting.BLUE + "/wt hideoff " + TextFormatting.WHITE + "- Toggle hiding indicator label when reacharound is OFF");
		source.sendMessage(TextFormatting.BLUE + "/wt togglemsg " + TextFormatting.WHITE + "- Toggle chat message when reacharound state changes");
		source.sendMessage(TextFormatting.BLUE + "/wt reset " + TextFormatting.WHITE + "- Reset all settings to defaults");
		source.sendMessage(TextFormatting.BLUE + "/helpwt " + TextFormatting.WHITE + "- Display this help menu");
	}

	@Override
	public void beforeGameStart() {
	}

	@Override
	public void afterGameStart() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc != null) {
			mcDataDir = mc.getMinecraftDir();
			WTConfig.setGameDir(mcDataDir);
			WTConfig.load();
		}
		HUD_REACHAROUND = HudComponents.register(
			new HudComponentReacharound("workerstweaks.reacharound", HudComponentReacharound.getDefaultLayout())
		);
	}

	public static int lastPlacedX = Integer.MIN_VALUE;
	public static int lastPlacedY = Integer.MIN_VALUE;
	public static int lastPlacedZ = Integer.MIN_VALUE;
	public static int placementCooldown = 0;

	public static void onClientTick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null || mc.activeCamera == null) return;

		// 1. KILL BTA native easy bridge (force canBridge = false regardless of BTA settings)
		mc.canBridge = false;

		// 2. Scan and update active hitpanels around player
		HitpanelManager.updatePanels(mc);

		// 3. Perform raycast against hitpanels ONLY if player is facing/targeting air (not a solid tile)
		boolean isTargetingSolidBlock = (mc.objectMouseOver instanceof HitResult.Tile);

		if (placementCooldown > 0) {
			placementCooldown--;
		}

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

			// Smart Position-Aware Placement:
			// Trigger placement instantly when transitioning into a NEW block space (0-tick latency on edge crossing),
			// or when placementCooldown expires for steady placement while staying in position.
			if (currentTargetedPanel != null && GameSettings.KEY_INTERACT != null && GameSettings.KEY_INTERACT.isPressed()) {
				float pitch = mc.thePlayer.xRot;
				int targetX = currentTargetedPanel.targetX;
				int targetY = currentTargetedPanel.targetY;
				int targetZ = currentTargetedPanel.targetZ;

				if (currentTargetedPanel.side == net.minecraft.core.util.helper.Side.TOP && pitch >= HitpanelManager.pitchThreshold) {
					targetY = currentTargetedPanel.parentY - 1;
				}

				boolean isNewBlockPos = (targetX != lastPlacedX || targetY != lastPlacedY || targetZ != lastPlacedZ);

				if (isNewBlockPos || placementCooldown <= 0) {
					boolean placed = handleRightClick();
					if (placed) {
						lastPlacedX = targetX;
						lastPlacedY = targetY;
						lastPlacedZ = targetZ;
						placementCooldown = 3; // 3-tick cooldown (~150ms) for stationary holding
					}
				}
			}
		} else {
			currentTargetedPanel = null;
		}

		// 4. Poll reacharound toggle keybind with edge detection
		if (KEY_TOGGLE_REACHAROUND != null) {
			boolean isPressed = KEY_TOGGLE_REACHAROUND.isPressed();
			if (isPressed && !wasToggleKeyPressed) {
				optionReacharound.value = !optionReacharound.value;
				WTConfig.save();
				if (mc.thePlayer != null && HudComponentReacharound.optionToggleMessage.value) {
					mc.thePlayer.sendMessage(TextFormatting.PURPLE + "[WorkersTweaks] " + TextFormatting.WHITE + "Reacharound: " + (optionReacharound.value ? TextFormatting.GREEN + "ENABLED" : TextFormatting.RED + "DISABLED"));
				}
			}
			wasToggleKeyPressed = isPressed;
		}

	}

	public static boolean handleRightClick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null || mc.hudIngame == null || currentTargetedPanel == null) return false;

		float pitch = mc.thePlayer.xRot;
		int targetX = currentTargetedPanel.targetX;
		int targetY = currentTargetedPanel.targetY;
		int targetZ = currentTargetedPanel.targetZ;

		boolean isDownward = false;
		if (currentTargetedPanel.side == net.minecraft.core.util.helper.Side.TOP && pitch >= HitpanelManager.pitchThreshold) {
			targetY = currentTargetedPanel.parentY - 1;
			isDownward = true;
		}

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

				// Native rainbow smooth-changing hue splash message on top of hotbar (debug only)
				if (HitpanelManager.debugMode) {
					if (isDownward) {
						((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("WorkersTweaks: Downward Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")", true);
						LOGGER.info("DEBUG 2: Placed block for Downward Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")");
					} else {
						((IHudIngame) mc.hudIngame).workerstweaks$setOverlayMessage("WorkersTweaks: Reacharound Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")", true);
						LOGGER.info("DEBUG 1: Placed block for Reacharound Bridging at (" + targetX + ", " + targetY + ", " + targetZ + ")");
					}
				}
				return true;
			}
		}
		return false;
	}
}
