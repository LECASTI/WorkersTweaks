package workerstweaks;

import workerstweaks.gui.HudComponentReacharound;
import workerstweaks.reacharound.HitpanelManager;

import java.io.*;
import java.util.Properties;

/**
 * Persists WorkersTweaks configuration to/from workerstweaks_options.txt
 * in the game's data directory. Loaded on game start, saved on every change.
 */
public class WTConfig {

    private static final String FILE_NAME = "workerstweaks_options.txt";
    private static File configFile = null;

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Set the game data dir once (called from afterGameStart). */
    public static void setGameDir(File gameDir) {
        configFile = new File(gameDir, FILE_NAME);
    }

    /** Load settings from disk. Safe to call before setGameDir (no-op). */
    public static void load() {
        if (configFile == null || !configFile.exists()) return;

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        } catch (IOException e) {
            WorkersTweaksMod.LOGGER.warn("[WorkersTweaks] Failed to load config: " + e.getMessage());
            return;
        }

        WorkersTweaksMod.optionReacharound.value = parseBool(props, "reacharound", true);
        HitpanelManager.scanRadius             = parseInt(props,  "scanRadius",     4,    1,   16);
        HitpanelManager.pitchThreshold         = parseFloat(props,"pitchThreshold", 85.0f, 0f, 90f);
        HitpanelManager.overlapAngle           = parseFloat(props,"overlapAngle",   2.0f,  0f, 90f);
        HitpanelManager.panelExtent            = parseFloat(props,"panelExtent",    0.50f, 0.05f, 1.0f);
        HudComponentReacharound.optionMonochrome.value    = parseBool(props, "hudMonochrome",    false);
        HudComponentReacharound.optionHideOff.value       = parseBool(props, "hudHideOff",       false);
        HudComponentReacharound.optionHideAll.value       = parseBool(props, "hudHideAll",       false);
        HudComponentReacharound.optionToggleMessage.value = parseBool(props, "hudToggleMessage", true);

        WorkersTweaksMod.LOGGER.info("[WorkersTweaks] Config loaded from " + configFile.getAbsolutePath());
    }

    /** Save current settings to disk. Safe to call if dir not set yet (no-op). */
    public static void save() {
        if (configFile == null) return;

        Properties props = new Properties();
        props.setProperty("reacharound",     String.valueOf(WorkersTweaksMod.optionReacharound.value));
        props.setProperty("scanRadius",      String.valueOf(HitpanelManager.scanRadius));
        props.setProperty("pitchThreshold",  String.valueOf(HitpanelManager.pitchThreshold));
        props.setProperty("overlapAngle",    String.valueOf(HitpanelManager.overlapAngle));
        props.setProperty("panelExtent",     String.valueOf(HitpanelManager.panelExtent));
        props.setProperty("hudMonochrome",  String.valueOf(HudComponentReacharound.optionMonochrome.value));
        props.setProperty("hudHideOff",     String.valueOf(HudComponentReacharound.optionHideOff.value));
        props.setProperty("hudHideAll",     String.valueOf(HudComponentReacharound.optionHideAll.value));
        props.setProperty("hudToggleMessage", String.valueOf(HudComponentReacharound.optionToggleMessage.value));

        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            props.store(fos, "WorkersTweaks configuration — edit with /wt commands in-game");
        } catch (IOException e) {
            WorkersTweaksMod.LOGGER.warn("[WorkersTweaks] Failed to save config: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static boolean parseBool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        return Boolean.parseBoolean(v.trim());
    }

    private static int parseInt(Properties p, String key, int def, int min, int max) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try { return Math.max(min, Math.min(max, Integer.parseInt(v.trim()))); }
        catch (NumberFormatException e) { return def; }
    }

    private static float parseFloat(Properties p, String key, float def, float min, float max) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try { return Math.max(min, Math.min(max, Float.parseFloat(v.trim()))); }
        catch (NumberFormatException e) { return def; }
    }
}
