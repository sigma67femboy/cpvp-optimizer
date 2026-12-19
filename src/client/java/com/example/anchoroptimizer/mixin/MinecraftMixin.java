package com.example.anchoroptimizer.mixin;

import com.example.anchoroptimizer.OptimizerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A "mixin" lets us add a little bit of our own code into a Minecraft class.
 * Here we add code to the start of Minecraft.tick(), which runs 20 times per second.
 *
 * Minecraft keeps a countdown called rightClickDelay. While you hold right-click,
 * you can only place something again once it reaches 0 (vanilla starts it at 4).
 * We simply lower that countdown, which makes placing anchors/crystals faster.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

	// Gives us access to Minecraft's private countdown field
	@Shadow
	private int rightClickDelay;

	@Inject(method = "tick", at = @At("HEAD"))
	private void anchorcrystaloptimizer$onTick(CallbackInfo ci) {
		OptimizerConfig config = OptimizerConfig.get();
		// "this" is the Minecraft object, so we can read its public fields through a cast
		Minecraft mc = (Minecraft) (Object) this;
		if (!config.enabled || mc.player == null || mc.level == null) {
			return;
		}

		Item held = mc.player.getMainHandItem().getItem();

		// Which block is the crosshair pointing at (if any)?
		boolean lookingAtAnchor = false;
		boolean lookingAtObsidian = false;
		if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
			BlockHitResult blockHit = (BlockHitResult) mc.hitResult;
			var state = mc.level.getBlockState(blockHit.getBlockPos());
			lookingAtAnchor = state.is(Blocks.RESPAWN_ANCHOR);
			lookingAtObsidian = state.is(Blocks.OBSIDIAN);
		}

		// Respawn anchor: holding an anchor or glowstone (charging) or looking at an anchor
		if (config.anchorsEnabled
				&& (held == Items.RESPAWN_ANCHOR || held == Items.GLOWSTONE || lookingAtAnchor)) {
			limitDelay(OptimizerConfig.speedToDelay(config.anchorSpeed));
		}

		// End crystal: holding a crystal or obsidian, or looking at obsidian
		if (config.crystalsEnabled
				&& (held == Items.END_CRYSTAL || held == Items.OBSIDIAN || lookingAtObsidian)) {
			limitDelay(OptimizerConfig.speedToDelay(config.crystalSpeed));
		}
	}

	/** Only ever lowers the countdown, never raises it. */
	private void limitDelay(int maxDelay) {
		if (this.rightClickDelay > maxDelay) {
			this.rightClickDelay = maxDelay;
		}
	}
}
