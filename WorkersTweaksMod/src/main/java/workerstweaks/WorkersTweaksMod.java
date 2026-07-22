package workerstweaks;

import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.OptionBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.util.GameStartEntrypoint;
import workerstweaks.helper.ReacharoundHelper;

public class WorkersTweaksMod implements ModInitializer, GameStartEntrypoint {
	public static final Logger LOGGER = LoggerFactory.getLogger("workerstweaks");
	public static final String MOD_ID = HalpLibe.registerMod("workerstweaks", true);

	// Reacharound option
	public static OptionBoolean optionReacharound = new OptionBoolean("option.workerstweaks.reacharound", true);

	@Override
	public void onInitialize() {
		LOGGER.info("WorkersTweaks initialized.");
	}

	@Override
	public void beforeGameStart() {
		// Setup before game start if needed
	}

	@Override
	public void afterGameStart() {
		// Setup after game start if needed
	}

	public static void onClientTick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc == null || mc.thePlayer == null) return;

		if (optionReacharound.value) {
			ReacharoundHelper.updateReacharound(mc);
		}
	}
}
