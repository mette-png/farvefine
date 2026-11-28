package dk.graaverden.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import dk.graaverden.Farve;
import dk.graaverden.Opgave;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** Animationer og lyde, når noget bliver klaret. */
final class Fejring {
	private Fejring() {
	}

	/** farve = -1 betyder regnbue. */
	private record Banner(String lille, String stor, String under, int farve, long start, long varighed) {
	}

	private record Besked(Opgave opgave, int accent, long start) {
	}

	/** Konfettistykke. Position og fart er målt i andele af skærmen. */
	private record Konfetti(float vx, float vy, float spin, float stoerrelse, int farve, long start) {
	}

	private record Lyd(SoundEvent lyd, float tone, float styrke, long tid) {
	}

	private static final long BESKED_TID = 2800;
	private static final long KONFETTI_TID = 3200;

	private static final Random TILFAELDIG = new Random();
	private static final List<Konfetti> konfetti = new ArrayList<>();
	private static final List<Lyd> lyde = new ArrayList<>();
	private static Banner banner;
	private static Besked besked;

	static void ryd() {
		banner = null;
		besked = null;
		konfetti.clear();
		lyde.clear();
	}

	static void velkommen() {
		banner = new Banner("VERDEN HAR MISTET SINE FARVER", "GRÅVERDEN", "Tryk J for at se udfordringerne",
				-2, Tilstand.nu() + 800, 6000);
	}

	static void opgave(Opgave klaret, int runde) {
		long nu = Tilstand.nu();
		int accent = runde < Farve.values().length ? Farve.values()[runde].argb : Tegn.HVID;
		besked = new Besked(klaret, accent, nu);

		// Tre stigende pling.
		for (int i = 0; i < 3; i++) {
			lyde.add(new Lyd(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f + i * 0.25f, 0.6f, nu + i * 110));
		}
	}

	static void farve(int indeks) {
		long nu = Tilstand.nu();
		Farve farve = Farve.values()[indeks];
		String under = indeks + 1 < Farve.values().length
				? "Næste farve: " + Farve.values()[indeks + 1].navn
				: "Alle farver er tilbage!";
		besked = null;
		banner = new Banner("NY FARVE LÅST OP", farve.navn.toUpperCase(), under, indeks, nu, 5200);
		spyt(farve.argb, 110, nu + 450);
		fanfare(nu);
	}

	static void altKlaret() {
		long nu = Tilstand.nu();
		besked = null;
		banner = new Banner("DU KLAREDE DET HELE", "REGNBUEMESTER", "Nu begynder de evige udfordringer",
				-1, nu, 7000);

		for (Farve farve : Farve.values()) {
			spyt(farve.argb, 24, nu + farve.ordinal() * 160L);
		}

		fanfare(nu);
	}

	private static void fanfare(long nu) {
		lyde.add(new Lyd(SoundEvents.BLOCK_BEACON_ACTIVATE, 1.4f, 0.7f, nu));

		for (int i = 0; i < 6; i++) {
			lyde.add(new Lyd(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.7f + i * 0.17f, 1.0f, nu + 450 + i * 120));
		}

		lyde.add(new Lyd(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 0.8f, nu + 500));
	}

	private static void spyt(int farve, int antal, long start) {
		for (int i = 0; i < antal; i++) {
			double vinkel = TILFAELDIG.nextDouble() * Math.PI * 2;
			float fart = 0.12f + TILFAELDIG.nextFloat() * 0.38f;
			int nuance = Tegn.bland(farve, TILFAELDIG.nextBoolean() ? Tegn.HVID : 0xFF000000,
					TILFAELDIG.nextFloat() * 0.3f);
			konfetti.add(new Konfetti((float) Math.cos(vinkel) * fart, (float) Math.sin(vinkel) * fart - 0.22f,
					(TILFAELDIG.nextFloat() - 0.5f) * 14, 2 + TILFAELDIG.nextFloat() * 3, nuance, start));
		}
	}

	/** Afspiller lyde på de rigtige tidspunkter. Kaldes hvert klient-tick. */
	static void tik() {
		long nu = Tilstand.nu();
		lyde.removeIf(l -> {
			if (l.tid() > nu) {
				return false;
			}

			MinecraftClient.getInstance().getSoundManager()
					.play(PositionedSoundInstance.ui(l.lyd(), l.tone(), l.styrke()));
			return true;
		});
	}

	static void tegn(DrawContext g, TextRenderer skrift) {
		long nu = Tilstand.nu();
		int bredde = g.getScaledWindowWidth();
		int hoejde = g.getScaledWindowHeight();

		tegnKonfetti(g, nu, bredde, hoejde);

		if (banner != null) {
			long t = nu - banner.start();

			if (t > banner.varighed()) {
				banner = null;
			} else if (t >= 0) {
				tegnBanner(g, skrift, banner, t, bredde, hoejde);
			}
		}

		if (besked != null) {
			long t = nu - besked.start();

			if (t > BESKED_TID) {
				besked = null;
			} else {
				tegnBesked(g, skrift, besked, t, bredde);
			}
		}
	}

	private static void tegnKonfetti(DrawContext g, long nu, int bredde, int hoejde) {
		konfetti.removeIf(k -> nu - k.start() > KONFETTI_TID);

		for (Konfetti k : konfetti) {
			float t = (nu - k.start()) / 1000f;

			if (t < 0) {
				continue;
			}

			// Luftmodstand udad og tyngdekraft nedad.
			float bremse = (1 - (float) Math.exp(-2.2f * t)) / 2.2f * 2.0f;
			float x = bredde * 0.5f + k.vx() * bremse * bredde;
			float y = hoejde * 0.33f + k.vy() * bremse * hoejde + 0.11f * t * t * hoejde;
			float synlig = Tegn.klem((KONFETTI_TID / 1000f - t) / 0.8f);

			g.getMatrices().pushMatrix();
			g.getMatrices().translate(x, y);
			g.getMatrices().rotate(k.spin() * t);
			// Bredden svinger, så det ligner papir der vender sig.
			g.getMatrices().scale(0.25f + 0.75f * Math.abs((float) Math.cos(k.spin() * t * 0.8f)), 1f);
			int s = Math.round(k.stoerrelse());
			g.fill(-s / 2, -s / 2, s - s / 2, s - s / 2, Tegn.alfa(k.farve(), synlig));
			g.getMatrices().popMatrix();
		}
	}

	private static void tegnBanner(DrawContext g, TextRenderer skrift, Banner b, long t, int bredde, int hoejde) {
		float ind = Tegn.ud(t / 450f);
		float synlig = Math.min(ind, Tegn.klem((b.varighed() - t) / 600f));
		int midtX = bredde / 2;
		int midtY = Math.round(hoejde * 0.30f);
		int accent = b.farve() >= 0 ? Farve.values()[b.farve()].argb
				: b.farve() == -1 ? Hud.regnbue(Tilstand.nu()) : Tegn.HVID;

		// Mørkt bånd der folder sig ud fra midten.
		int halv = Math.round(34 * ind);
		g.fill(0, midtY - halv, bredde, midtY + halv, Tegn.alfa(0xB0000000, synlig));
		int stregBredde = Math.round(bredde * 0.5f * Tegn.ud((t - 150) / 700f));
		g.fill(midtX - stregBredde, midtY - halv, midtX + stregBredde, midtY - halv + 1, Tegn.alfa(accent, synlig));
		g.fill(midtX - stregBredde, midtY + halv - 1, midtX + stregBredde, midtY + halv, Tegn.alfa(accent, synlig));

		Tegn.midtTekst(g, skrift, b.lille(), midtX, midtY - 22, 1f, Tegn.alfa(Tegn.DAEMPET, synlig));

		// Det store ord hopper ind et bogstav ad gangen.
		String ord = b.stor();
		float skala = Math.min(3f, (bredde - 20) / (float) Math.max(1, skrift.getWidth(ord) + ord.length()));
		float x = midtX - (skrift.getWidth(ord) + ord.length() - 1) * skala / 2;

		for (int i = 0; i < ord.length(); i++) {
			String tegn = ord.substring(i, i + 1);
			float bogstavTid = (t - 220 - i * 55) / 420f;
			float tegnBredde = (skrift.getWidth(tegn) + 1) * skala;

			if (bogstavTid > 0) {
				float boelge = (float) Math.sin(t / 180.0 - i * 0.6) * 1.2f;
				float y = midtY - 1 + (1 - Tegn.hop(bogstavTid)) * 18 + boelge;
				int farve = b.farve() == -1 ? Hud.regnbue(Tilstand.nu() + i * 600L) : accent;
				Tegn.midtTekst(g, skrift, tegn, x + tegnBredde / 2, y, skala, Tegn.alfa(farve, synlig));
			}

			x += tegnBredde;
		}

		Tegn.midtTekst(g, skrift, b.under(), midtX, midtY + 23, 1f,
				Tegn.alfa(Tegn.HVID, Math.min(synlig, Tegn.klem((t - 900) / 500f))));
	}

	private static void tegnBesked(DrawContext g, TextRenderer skrift, Besked b, long t, int bredde) {
		float ind = Tegn.hop(t / 420f);
		float ud = Tegn.ud((t - (BESKED_TID - 350)) / 350f);
		int w = Math.max(150, skrift.getWidth(b.opgave().titel()) + 54);
		int x = (bredde - w) / 2;
		int y = Math.round(-40 + 48 * ind - 50 * ud);

		Tegn.panel(g, x, y, w, 32, 0xF0141418, Tegn.bland(Tegn.HVID, Tegn.KANT, t / 700f));
		g.drawItem(new ItemStack(b.opgave().ikon()), x + 8, y + 8);
		Tegn.tekst(g, skrift, "Udfordring klaret!", x + 31, y + 6, b.accent());
		Tegn.tekst(g, skrift, b.opgave().titel(), x + 31, y + 18, Tegn.HVID);

		if (t > 250) {
			Tegn.flueben(g, x + w - 15, y + 5, Tegn.HVID);
		}

		// Stjerneskud ud fra panelet.
		float gnist = t / 700f;

		if (gnist < 1) {
			for (int i = 0; i < 18; i++) {
				double vinkel = i * Math.PI * 2 / 18;
				int px = Math.round(bredde / 2f + (float) Math.cos(vinkel) * (w * 0.5f + 28 * Tegn.ud(gnist)));
				int py = Math.round(y + 16 + (float) Math.sin(vinkel) * (16 + 22 * Tegn.ud(gnist)));
				g.fill(px, py, px + 2, py + 2, Tegn.alfa(i % 2 == 0 ? Tegn.HVID : b.accent(), 1 - gnist));
			}
		}
	}
}
