package dk.graaverden;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class Graaverden implements ModInitializer {
	public static final String MOD_ID = "graaverden";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private static Spil spil;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(TilstandPayload.ID, TilstandPayload.CODEC);

		ServerLifecycleEvents.SERVER_STARTED.register(server -> spil = new Spil(server));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> spil = null);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (spil != null) {
				spil.tik();
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (spil != null) {
				spil.send(handler.player, TilstandPayload.SYNK);
			}
		});

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (spil != null && !world.isClient() && !player.isSpectator() && entity instanceof SheepEntity) {
				spil.daskFaar();
			}

			return ActionResult.PASS;
		});

		// Snydekommandoer til test. Kræver at cheats er slået til.
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> dispatcher.register(
				literal("graa")
						.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
						.then(literal("spring").executes(context -> {
							spil.klar();
							return svar(context.getSource(), "Sprang udfordringen over.");
						}))
						.then(literal("nulstil").executes(context -> {
							spil.saetTrin(0);
							return svar(context.getSource(), "Alt er gråt igen.");
						}))
						.then(literal("trin")
								.then(argument("nummer", IntegerArgumentType.integer(0, 10000)).executes(context -> {
									int trin = IntegerArgumentType.getInteger(context, "nummer");
									spil.saetTrin(trin);
									return svar(context.getSource(), "Hoppede til trin " + trin + ".");
								})))));
	}

	private static int svar(ServerCommandSource kilde, String tekst) {
		kilde.sendFeedback(() -> Text.literal(tekst), false);
		return 1;
	}
}
