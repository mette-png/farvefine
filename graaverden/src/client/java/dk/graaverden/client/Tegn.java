package dk.graaverden.client;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Små hjælpere til at tegne pænt. */
final class Tegn {
	private Tegn() {
	}

	static final int HVID = 0xFFFFFFFF;
	static final int DAEMPET = 0xFFA8A8B0;
	static final int PANEL = 0xD8141418;
	static final int KANT = 0xFF34343C;

	static float klem(float t) {
		return Math.clamp(t, 0f, 1f);
	}

	/** Hurtig start, blød landing. */
	static float ud(float t) {
		float u = 1 - klem(t);
		return 1 - u * u * u;
	}

	/** Skyder lidt over målet og falder på plads. */
	static float hop(float t) {
		float u = klem(t) - 1;
		return 1 + 2.7f * u * u * u + 1.7f * u * u;
	}

	/** Ganger farvens gennemsigtighed. */
	static int alfa(int argb, float a) {
		int ny = Math.round((argb >>> 24) * klem(a));
		return ny << 24 | argb & 0x00FFFFFF;
	}

	static int bland(int a, int b, float t) {
		t = klem(t);
		int resultat = 0;

		for (int skift = 0; skift <= 24; skift += 8) {
			int fra = a >>> skift & 0xFF;
			int til = b >>> skift & 0xFF;
			resultat |= Math.round(fra + (til - fra) * t) << skift;
		}

		return resultat;
	}

	/** Rektangel med afrundede hjørner (ét pixel). */
	static void panel(DrawContext g, int x, int y, int b, int h, int fyld, int kant) {
		g.fill(x + 1, y, x + b - 1, y + 1, kant);
		g.fill(x + 1, y + h - 1, x + b - 1, y + h, kant);
		g.fill(x, y + 1, x + 1, y + h - 1, kant);
		g.fill(x + b - 1, y + 1, x + b, y + h - 1, kant);
		g.fill(x + 1, y + 1, x + b - 1, y + h - 1, fyld);
	}

	static void bjaelke(DrawContext g, int x, int y, int b, int h, float andel, int farve) {
		g.fill(x, y, x + b, y + h, 0xFF2A2A30);
		int fyldt = Math.round(b * klem(andel));

		if (fyldt > 0) {
			g.fill(x, y, x + fyldt, y + h, farve);
			g.fill(x, y, x + fyldt, y + 1, bland(farve, HVID, 0.35f));
		}
	}

	/** Flueben tegnet i pixels. */
	static void flueben(DrawContext g, int x, int y, int farve) {
		int[][] punkter = {{0, 3}, {1, 4}, {2, 5}, {3, 4}, {4, 3}, {5, 2}, {6, 1}};

		for (int[] p : punkter) {
			g.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 2, farve);
		}
	}

	static void tekst(DrawContext g, TextRenderer skrift, String tekst, int x, int y, int farve) {
		// Næsten usynlig tekst springes over, ellers tegner Minecraft den helt synlig.
		if (farve >>> 24 > 8) {
			g.drawText(skrift, tekst, x, y, farve, true);
		}
	}

	/** Tekst centreret om (x, y) i en valgfri størrelse. */
	static void midtTekst(DrawContext g, TextRenderer skrift, String tekst, float x, float y, float skala, int farve) {
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(x, y);
		g.getMatrices().scale(skala, skala);
		tekst(g, skrift, tekst, -skrift.getWidth(tekst) / 2, -4, farve);
		g.getMatrices().popMatrix();
	}

	/** Venstrestillet tekst, der skrumpes, hvis den er bredere end pladsen. */
	static void pasTekst(DrawContext g, TextRenderer skrift, String tekst, int x, int y, int bredde, int farve) {
		float skala = Math.min(1f, bredde / (float) Math.max(1, skrift.getWidth(tekst)));
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(x, y);
		g.getMatrices().scale(skala, skala);
		tekst(g, skrift, tekst, 0, 0, farve);
		g.getMatrices().popMatrix();
	}
}
