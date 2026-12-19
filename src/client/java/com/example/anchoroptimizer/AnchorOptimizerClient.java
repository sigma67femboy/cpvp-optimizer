package com.example.anchoroptimizer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs once when the game starts (client side only).
 * It loads the config and registers three key binds.
 */
public class AnchorOptimizerClient implements ClientModInitializer {

	public static final String MOD_ID = "anchorcrystaloptimizer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping toggleKey;
	private static KeyMapping cycleAnchorKey;
	private static KeyMapping cycleCrystalKey;

	@Override
	public void onInitializeClient() {
		OptimizerConfig.load();

		// A category groups our keys together in Options > Controls > Key Binds
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.anchorcrystaloptimizer.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));
		cycleAnchorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.anchorcrystaloptimizer.cycle_anchor", InputConstants.Type.KEYSYM, InputConstants.KEY_O, category));
		cycleCrystalKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.anchorcrystaloptimizer.cycle_crystal", InputConstants.Type.KEYSYM, InputConstants.KEY_I, category));

		// Check the keys once per client tick
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			OptimizerConfig config = OptimizerConfig.get();

			while (toggleKey.consumeClick()) {
				config.enabled = !config.enabled;
				OptimizerConfig.save();
				say(client, "Optimizer: " + (config.enabled ? "ON" : "OFF"));
			}
			while (cycleAnchorKey.consumeClick()) {
				config.anchorSpeed = config.anchorSpeed % 4 + 1; // 1 -> 2 -> 3 -> 4 -> 1
				OptimizerConfig.save();
				say(client, "Anchor speed: " + config.anchorSpeed + "x");
			}
			while (cycleCrystalKey.consumeClick()) {
				config.crystalSpeed = config.crystalSpeed % 4 + 1;
				OptimizerConfig.save();
				say(client, "Crystal speed: " + config.crystalSpeed + "x");
			}
		});
	}

	private static void say(net.minecraft.client.Minecraft client, String text) {
		if (client.player != null) {
			client.player.sendSystemMessage(Component.literal("[Optimizer] " + text));
		}
	}
}
