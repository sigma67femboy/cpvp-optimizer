package com.example.anchoroptimizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Holds the mod's settings and saves/loads them from a small JSON file:
 *   <minecraft folder>/config/anchorcrystaloptimizer.json
 *
 * Speed levels (same idea as the original mod):
 *   1 = vanilla (no change)
 *   2 = place every 2 ticks
 *   3 = place every tick
 *   4 = no delay at all
 */
public class OptimizerConfig {

	// ----- settings (public so Gson can read/write them) -----
	public boolean enabled = true;          // master switch
	public boolean anchorsEnabled = true;   // respawn anchor option
	public boolean crystalsEnabled = true;  // end crystal option
	public int anchorSpeed = 2;             // 1-4
	public int crystalSpeed = 2;            // 1-4

	// ----- save / load plumbing -----
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE =
			FabricLoader.getInstance().getConfigDir().resolve("anchorcrystaloptimizer.json");

	private static OptimizerConfig instance = new OptimizerConfig();

	public static OptimizerConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try {
				OptimizerConfig loaded = GSON.fromJson(Files.readString(FILE), OptimizerConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (Exception e) {
				AnchorOptimizerClient.LOGGER.warn("Could not read config, using defaults", e);
			}
		}
		instance.clamp();
		save(); // writes the file so you can find and edit it
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			AnchorOptimizerClient.LOGGER.warn("Could not save config", e);
		}
	}

	/** Keeps speeds inside the allowed 1-4 range, even if the file was edited by hand. */
	private void clamp() {
		anchorSpeed = Math.max(1, Math.min(4, anchorSpeed));
		crystalSpeed = Math.max(1, Math.min(4, crystalSpeed));
	}

	/**
	 * Converts a speed level into the maximum right-click delay (in ticks) we allow.
	 * Vanilla uses 4 ticks between right-clicks while holding the button.
	 */
	public static int speedToDelay(int speed) {
		return switch (speed) {
			case 2 -> 2;
			case 3 -> 1;
			case 4 -> 0;
			default -> 4; // 1 = vanilla, no change
		};
	}
}
