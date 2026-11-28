package dk.graaverden.client;

import dk.graaverden.Farve;
import dk.graaverden.Opgave;
import dk.graaverden.Udfordringer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Oversigten over alle farver og udfordringer (tast J). */
class FarveSkaerm extends Screen {
	private static final int KORT_B = 148;
	private static final int KORT_H = 68;
	private static final int LUFT = 6;
	private static final int BREDDE = KORT_B * 3 + LUFT * 2;
	private static final int HOEJDE = 46 + KORT_H * 3 + LUFT * 2 + 18;

	private final long aabnet = Tilstand.nu();

	FarveSkaerm() {
		super(Text.literal("Gråverden"));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public boolean keyPressed(KeyInput tast) {
		if (GraaverdenClient.menuTast.matchesKey(tast)) {
			close();
			return true;
		}

		return super.keyPressed(tast);
	}

	@Override
	public void renderBackground(DrawContext g, int musX, int musY, float delta) {
		float t = Tegn.ud((Tilstand.nu() - aabnet) / 250f);
		g.fill(0, 0, width, height, Tegn.alfa(0xC0000000, t));
	}

	@Override
	public void render(DrawContext g, int musX, int musY, float delta) {
		super.render(g, musX, musY, delta);

		long t = Tilstand.nu() - aabnet;
		// Skalér hele oversigten ned, hvis vinduet er lille.
		float skala = Math.min(1f, Math.min((width - 12) / (float) BREDDE, (height - 12) / (float) HOEJDE));
		float venstre = (width - BREDDE * skala) / 2;
		float top = (height - HOEJDE * skala) / 2;
		float lokalX = (musX - venstre) / skala;
		float lokalY = (musY - top) / skala;

		g.getMatrices().pushMatrix();
		g.getMatrices().translate(venstre, top);
		g.getMatrices().scale(skala, skala);

		titel(g, t);

		for (int i = 0; i < 9; i++) {
			int x = i % 3 * (KORT_B + LUFT);
			int y = 46 + i / 3 * (KORT_H + LUFT);
			float ind = (t - i * 45) / 380f;

			if (ind > 0) {
				boolean peger = lokalX >= x && lokalX < x + KORT_B && lokalY >= y && lokalY < y + KORT_H;
				kort(g, i, x, y + Math.round((1 - Tegn.hop(ind)) * 24) - (peger ? 2 : 0), peger);
			}
		}

		int evige = Tilstand.trin() - Udfordringer.ANTAL_FASTE;
		String bund = evige >= 0
				? "Evig udfordring #" + (evige + 1) + ": " + Udfordringer.hent(Tilstand.trin()).titel()
				: "Luk med J eller Esc  •  Skjul panelet i spillet med H";
		Tegn.midtTekst(g, textRenderer, bund, BREDDE / 2f, HOEJDE - 6, 1f, Tegn.DAEMPET);

		g.getMatrices().popMatrix();
	}

	/** Titlen hvor hvert bogstav har sin farve, så den vågner efterhånden som man låser op. */
	private void titel(DrawContext g, long t) {
		String ord = "GRÅVERDEN";
		float skala = 2.5f;
		float x = (BREDDE - (textRenderer.getWidth(ord) + ord.length() - 1) * skala) / 2;

		for (int i = 0; i < ord.length(); i++) {
			String tegn = ord.substring(i, i + 1);
			float tegnBredde = (textRenderer.getWidth(tegn) + 1) * skala;
			float y = 12 + (float) Math.sin(t / 320.0 - i * 0.55) * 1.5f;
			Tegn.midtTekst(g, textRenderer, tegn, x + tegnBredde / 2, y, skala, Farve.values()[i % 8].argb);
			x += tegnBredde;
		}

		Tegn.midtTekst(g, textRenderer, Tilstand.antalFarver() + " af 8 farver låst op", BREDDE / 2f, 32, 1f,
				Tegn.HVID);
	}

	private void kort(DrawContext g, int runde, int x, int y, boolean peger) {
		int trin = Tilstand.trin();
		int foersteTrin = runde * Udfordringer.PR_RUNDE;
		boolean klaret = trin >= foersteTrin + Udfordringer.PR_RUNDE;
		boolean igang = !klaret && trin >= foersteTrin;
		boolean bonus = runde >= Farve.values().length;
		int accent = bonus ? Hud.regnbue(Tilstand.nu()) : Farve.values()[runde].argb;
		String navn = bonus ? "Regnbue (bonus)" : Farve.values()[runde].navn;

		float puls = igang ? 0.5f + 0.5f * (float) Math.sin(Tilstand.nu() / 300.0) : 0;
		int kant = peger ? Tegn.HVID : igang ? Tegn.bland(Tegn.KANT, Tegn.HVID, puls) : klaret ? accent : Tegn.KANT;

		Tegn.panel(g, x, y, KORT_B, KORT_H, klaret || igang ? 0xF01C1C22 : 0xE0101014, kant);
		g.fill(x + 1, y + 1, x + KORT_B - 1, y + 4, klaret || igang ? accent : 0xFF3A3A42);
		Tegn.tekst(g, textRenderer, navn, x + 7, y + 8, klaret || igang ? Tegn.HVID : Tegn.DAEMPET);

		if (klaret) {
			Tegn.flueben(g, x + KORT_B - 14, y + 8, Tegn.HVID);
		} else if (!igang) {
			laas(g, x + KORT_B - 13, y + 7);
		}

		for (int j = 0; j < Udfordringer.PR_RUNDE; j++) {
			int nummer = foersteTrin + j;
			int linjeY = y + 21 + j * 15;

			if (!klaret && !igang) {
				// Kommende runder holdes hemmelige.
				Tegn.tekst(g, textRenderer, "? ? ?", x + 28, linjeY + 3, 0xFF606068);
				continue;
			}

			Opgave opgave = Udfordringer.hent(nummer);
			g.getMatrices().pushMatrix();
			g.getMatrices().translate(x + 8, linjeY);
			g.getMatrices().scale(0.8f, 0.8f);
			g.drawItem(new ItemStack(opgave.ikon()), 0, 0);
			g.getMatrices().popMatrix();

			int farve = nummer < trin ? Tegn.DAEMPET : nummer == trin ? Tegn.HVID : 0xFF74747C;
			String tekst = opgave.titel();

			if (nummer == trin && opgave.maal() > 1) {
				tekst += " (" + Tilstand.antal() + "/" + opgave.maal() + ")";
			}

			Tegn.pasTekst(g, textRenderer, tekst, x + 25, linjeY + 3, KORT_B - 40, farve);

			if (nummer < trin) {
				Tegn.flueben(g, x + KORT_B - 13, linjeY + 3, accent);
			} else if (nummer == trin) {
				int skub = Math.round(puls * 2);
				Tegn.tekst(g, textRenderer, "<", x + KORT_B - 12 + skub, linjeY + 3, accent);
			}
		}
	}

	private static void laas(DrawContext g, int x, int y) {
		int farve = 0xFF74747C;
		g.fill(x + 1, y, x + 5, y + 1, farve);
		g.fill(x + 1, y + 1, x + 2, y + 4, farve);
		g.fill(x + 4, y + 1, x + 5, y + 4, farve);
		g.fill(x, y + 4, x + 6, y + 9, farve);
		g.fill(x + 2, y + 5, x + 4, y + 7, 0xFF101014);
	}
}
