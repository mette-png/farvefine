package dk.graaverden.client;

import dk.graaverden.Farve;
import dk.graaverden.Opgave;
import dk.graaverden.Udfordringer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

/** Det lille panel i øverste venstre hjørne med den aktuelle udfordring. */
final class Hud {
	private Hud() {
	}

	static boolean skjult;
	private static float vistAndel;
	private static int vistTrin = -1;
	private static long sidsteBillede;

	static void tegn(DrawContext g) {
		MinecraftClient klient = MinecraftClient.getInstance();

		if (!Tilstand.aktiv() || klient.options.hudHidden) {
			return;
		}

		if (!skjult) {
			panel(g, klient.textRenderer);
		}

		Fejring.tegn(g, klient.textRenderer);
	}

	private static void panel(DrawContext g, TextRenderer skrift) {
		int trin = Tilstand.trin();
		Opgave opgave = Udfordringer.hent(trin);
		long nu = Tilstand.nu();

		// Bjælken glider mod sin nye værdi i stedet for at hoppe.
		float maal = Tilstand.antal() / (float) opgave.maal();

		if (trin != vistTrin) {
			vistTrin = trin;
			vistAndel = 0;
		}

		float dt = Math.min(100, nu - sidsteBillede);
		sidsteBillede = nu;
		vistAndel += (maal - vistAndel) * (1 - (float) Math.exp(-dt / 140f));

		float ind = Tegn.hop((nu - Tilstand.nyOpgave) / 500f);
		int b = 176;
		int h = 62;
		int x = Math.round(-b - 8 + (b + 14) * ind);
		int y = 6;

		int runde = trin / Udfordringer.PR_RUNDE;
		int accent;
		String overskrift;

		if (runde < Farve.values().length) {
			Farve farve = Farve.values()[runde];
			accent = farve.argb;
			overskrift = "LÅS " + farve.navn.toUpperCase() + " OP  " + (trin % 3 + 1) + "/3";
		} else if (trin < Udfordringer.ANTAL_FASTE) {
			accent = regnbue(nu);
			overskrift = "REGNBUERUNDEN  " + (trin % 3 + 1) + "/3";
		} else {
			accent = regnbue(nu);
			overskrift = "EVIG UDFORDRING #" + (trin - Udfordringer.ANTAL_FASTE + 1);
		}

		float blink = 1 - Tegn.klem((nu - Tilstand.sidsteFremskridt) / 400f);

		Tegn.panel(g, x, y, b, h, Tegn.PANEL, Tegn.bland(Tegn.KANT, Tegn.HVID, blink));
		g.fill(x + 1, y + 1, x + 3, y + h - 1, accent);

		Tegn.pasTekst(g, skrift, overskrift, x + 8, y + 6, b - 14, Tegn.DAEMPET);
		g.drawItem(new ItemStack(opgave.ikon()), x + 7, y + 18);
		Tegn.pasTekst(g, skrift, opgave.titel(), x + 28, y + 18, b - 34, Tegn.HVID);
		Tegn.pasTekst(g, skrift, opgave.tip(), x + 28, y + 29, b - 34, Tegn.DAEMPET);

		String taeller = Tilstand.antal() + "/" + opgave.maal();
		int taellerBredde = skrift.getWidth(taeller);
		Tegn.bjaelke(g, x + 8, y + 42, b - 22 - taellerBredde, 5, vistAndel, accent);
		Tegn.tekst(g, skrift, taeller, x + b - 7 - taellerBredde, y + 41, Tegn.HVID);

		// Otte små farveprøver. Den næste pulserer.
		int proeveBredde = (b - 16 - 7 * 2) / 8;

		for (Farve farve : Farve.values()) {
			int i = farve.ordinal();
			int px = x + 8 + i * (proeveBredde + 2);

			if (i < Tilstand.antalFarver()) {
				g.fill(px, y + 52, px + proeveBredde, y + 57, farve.argb);
			} else {
				float puls = i == runde ? 0.5f + 0.5f * (float) Math.sin(nu / 260.0) : 0;
				g.fill(px, y + 52, px + proeveBredde, y + 57, Tegn.bland(0xFF2A2A30, 0xFF8A8A92, puls));
			}
		}
	}

	/** En farve der langsomt skifter gennem de otte farver. */
	static int regnbue(long tid) {
		Farve[] farver = Farve.values();
		int i = (int) (tid / 600 % farver.length);
		return Tegn.bland(farver[i].argb, farver[(i + 1) % farver.length].argb, tid % 600 / 600f);
	}
}
