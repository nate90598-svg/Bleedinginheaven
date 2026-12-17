package bleedinginheaven.client;

import bleedinginheaven.BleedingInHeaven;
import bleedinginheaven.LockPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.Identifier;

public class BleedingInHeavenClient implements ClientModInitializer {
	private static final String MESSAGE = "Mommy froze you";
	private static volatile long lockedUntilMs = 0L;

	public static boolean isLocked() {
		return System.currentTimeMillis() < lockedUntilMs;
	}

	private static void releaseAllKeys(Minecraft client) {
		for (KeyMapping key : client.options.keyMappings) {
			key.setDown(false);
		}
	}

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(LockPayload.ID, (payload, context) -> {
			Minecraft client = context.client();
			lockedUntilMs = System.currentTimeMillis() + payload.seconds() * 1000L;
			releaseAllKeys(client);
			client.setScreen(null);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (lockedUntilMs == 0L) return;
			if (isLocked()) {
				releaseAllKeys(client);
				if (client.screen != null) {
					client.setScreen(null);
				}
			} else {
				lockedUntilMs = 0L;
			}
		});

		HudElementRegistry.addLast(
			Identifier.fromNamespaceAndPath(BleedingInHeaven.MOD_ID, "frozen_overlay"),
			(graphics, tickCounter) -> {
				if (!isLocked()) return;
				Font font = Minecraft.getInstance().font;
				int w = graphics.guiWidth();
				int h = graphics.guiHeight();
				graphics.fill(0, 0, w, h, 0x99000000);
				graphics.pose().pushMatrix();
				graphics.pose().translate(w / 2f, h / 2f);
				graphics.pose().scale(3f);
				graphics.drawString(font, MESSAGE, -font.width(MESSAGE) / 2, -4, 0xFFFF69B4);
				graphics.pose().popMatrix();
			});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lockedUntilMs = 0L);
	}
}
