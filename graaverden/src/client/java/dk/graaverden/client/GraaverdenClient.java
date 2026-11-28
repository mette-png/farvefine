package dk.graaverden.client;

import org.lwjgl.glfw.GLFW;

import dk.graaverden.Graaverden;
import dk.graaverden.TilstandPayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;

public class GraaverdenClient implements ClientModInitializer {
	static KeyBinding menuTast;
	private static KeyBinding hudTast;

	@Override
	public void onInitializeClient() {
		KeyBinding.Category kategori = KeyBinding.Category.create(Identifier.of(Graaverden.MOD_ID, "taster"));
		menuTast = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.graaverden.menu", GLFW.GLFW_KEY_J, kategori));
		hudTast = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.graaverden.hud", GLFW.GLFW_KEY_H, kategori));

		ClientLifecycleEvents.CLIENT_STARTED.register(Farvefilter::opret);

		ClientPlayNetworking.registerGlobalReceiver(TilstandPayload.ID,
				(besked, context) -> Tilstand.modtag(besked));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, klient) -> klient.execute(Tilstand::nulstil));

		HudElementRegistry.addLast(Identifier.of(Graaverden.MOD_ID, "hud"),
				(context, tickCounter) -> Hud.tegn(context));

		ClientTickEvents.END_CLIENT_TICK.register(klient -> {
			Fejring.tik();

			while (menuTast.wasPressed()) {
				if (Tilstand.aktiv() && klient.currentScreen == null) {
					klient.setScreen(new FarveSkaerm());
				}
			}

			while (hudTast.wasPressed()) {
				Hud.skjult = !Hud.skjult;
			}
		});
	}
}
