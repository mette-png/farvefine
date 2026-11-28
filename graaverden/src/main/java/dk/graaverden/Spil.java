package dk.graaverden;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.World;

/**
 * Serverens del af spillet. Fremskridtet er fælles for alle spillere i verdenen
 * og gemmes i filen graaverden.json i verdensmappen.
 */
public final class Spil {
	private static final Gson GSON = new Gson();

	private static final class Gemt {
		int trin;
		int antal;
	}

	private final MinecraftServer server;
	private final Path fil;
	private Gemt gemt = new Gemt();
	/** Sidst sete statistikværdi pr. spiller, så kun nye drab og måltider tæller. */
	private final Map<UUID, Integer> sidsteStat = new HashMap<>();
	private int pause = 40;
	private int tik;

	Spil(MinecraftServer server) {
		this.server = server;
		this.fil = server.getSavePath(WorldSavePath.ROOT).resolve("graaverden.json");

		if (Files.exists(fil)) {
			try {
				Gemt laest = GSON.fromJson(Files.readString(fil), Gemt.class);

				if (laest != null) {
					gemt = laest;
				}
			} catch (IOException | RuntimeException e) {
				Graaverden.LOG.error("Kunne ikke læse {}", fil, e);
			}
		}
	}

	private void gem() {
		try {
			Files.writeString(fil, GSON.toJson(gemt));
		} catch (IOException e) {
			Graaverden.LOG.error("Kunne ikke gemme {}", fil, e);
		}
	}

	void tik() {
		if (pause > 0) {
			pause--;
			return;
		}

		if (++tik % 5 != 0) {
			return;
		}

		Opgave opgave = Udfordringer.hent(gemt.trin);
		List<ServerPlayerEntity> spillere = server.getPlayerManager().getPlayerList();
		int nyt = gemt.antal;
		int bedsteBeholdning = 0;

		for (ServerPlayerEntity spiller : spillere) {
			if (spiller.isSpectator()) {
				continue;
			}

			switch (opgave.type()) {
				case SKAF -> bedsteBeholdning = Math.max(bedsteBeholdning, taelTing(spiller, opgave));
				case DRAEB -> nyt += nyeSidenSidst(spiller,
						spiller.getStatHandler().getStat(Stats.KILLED.getOrCreateStat(opgave.mob())));
				case BRUG -> nyt += nyeSidenSidst(spiller,
						spiller.getStatHandler().getStat(Stats.USED.getOrCreateStat(opgave.brugt())));
				case REJS -> {
					boolean fremme = spiller.getEntityWorld().getRegistryKey()
							== ("nether".equals(opgave.sted()) ? World.NETHER : World.END);

					if (fremme) {
						nyt = 1;
					}
				}
				case BEDRIFT -> {
					AdvancementEntry bedrift = server.getAdvancementLoader()
							.get(Identifier.of("minecraft", opgave.sted()));

					if (bedrift != null && spiller.getAdvancementTracker().getProgress(bedrift).isDone()) {
						nyt = 1;
					}
				}
				case RUSTNING -> {
					if (harRustning(spiller)) {
						nyt = 1;
					}
				}
				case DASK_FAAR -> {
					// Håndteres af daskFaar()
				}
			}
		}

		if (opgave.type() == Opgave.Type.SKAF && !spillere.isEmpty()) {
			nyt = bedsteBeholdning;
		}

		saetAntal(Math.min(nyt, opgave.maal()));
	}

	void daskFaar() {
		if (pause <= 0 && Udfordringer.hent(gemt.trin).type() == Opgave.Type.DASK_FAAR) {
			saetAntal(1);
		}
	}

	private void saetAntal(int antal) {
		if (antal >= Udfordringer.hent(gemt.trin).maal()) {
			klar();
		} else if (antal != gemt.antal) {
			gemt.antal = antal;
			gem();
			sendTilAlle(TilstandPayload.SYNK);
		}
	}

	private static int taelTing(ServerPlayerEntity spiller, Opgave opgave) {
		PlayerInventory inventar = spiller.getInventory();
		int sum = 0;

		for (int i = 0; i < inventar.size(); i++) {
			ItemStack stak = inventar.getStack(i);

			if (!stak.isEmpty() && opgave.ting().test(stak)) {
				sum += stak.getCount();
			}
		}

		return sum;
	}

	private int nyeSidenSidst(ServerPlayerEntity spiller, int nu) {
		Integer foer = sidsteStat.put(spiller.getUuid(), nu);
		return foer == null ? 0 : Math.max(0, nu - foer);
	}

	private static boolean harRustning(ServerPlayerEntity s) {
		return s.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.NETHERITE_HELMET)
				&& s.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.NETHERITE_CHESTPLATE)
				&& s.getEquippedStack(EquipmentSlot.LEGS).isOf(Items.NETHERITE_LEGGINGS)
				&& s.getEquippedStack(EquipmentSlot.FEET).isOf(Items.NETHERITE_BOOTS);
	}

	/** Markér den aktuelle opgave som klaret. */
	void klar() {
		Opgave klaret = Udfordringer.hent(gemt.trin);
		gemt.trin++;
		gemt.antal = 0;
		sidsteStat.clear();
		gem();

		int haendelse = TilstandPayload.OPGAVE_KLARET;

		if (gemt.trin == Udfordringer.ANTAL_FASTE) {
			haendelse = TilstandPayload.ALT_KLARET;
		} else if (gemt.trin % Udfordringer.PR_RUNDE == 0
				&& gemt.trin / Udfordringer.PR_RUNDE <= Farve.values().length) {
			haendelse = TilstandPayload.FARVE_LAAST_OP;
		}

		// Giv animationen tid til at spille færdig, før næste opgave kan klares.
		pause = haendelse == TilstandPayload.OPGAVE_KLARET ? 60 : 140;

		for (ServerPlayerEntity spiller : server.getPlayerManager().getPlayerList()) {
			spiller.sendMessage(Text.literal("✔ Udfordring klaret: " + klaret.titel()).formatted(Formatting.WHITE));
		}

		sendTilAlle(haendelse);
	}

	void saetTrin(int trin) {
		gemt.trin = Math.max(0, trin);
		gemt.antal = 0;
		sidsteStat.clear();
		pause = 40;
		gem();
		sendTilAlle(TilstandPayload.SYNK);
	}

	void send(ServerPlayerEntity spiller, int haendelse) {
		if (ServerPlayNetworking.canSend(spiller, TilstandPayload.ID)) {
			ServerPlayNetworking.send(spiller, new TilstandPayload(gemt.trin, gemt.antal, haendelse));
		}
	}

	private void sendTilAlle(int haendelse) {
		for (ServerPlayerEntity spiller : server.getPlayerManager().getPlayerList()) {
			send(spiller, haendelse);
		}
	}
}
