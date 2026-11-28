package dk.graaverden.client;

import dk.graaverden.Opgave;
import dk.graaverden.TilstandPayload;
import dk.graaverden.Udfordringer;

/** Klientens kopi af fremskridtet plus tidspunkter til animationer. */
public final class Tilstand {
	private Tilstand() {
	}

	/** Hvor længe bølgen venter, før den starter. */
	private static final long BOELGE_VENT = 500;
	/** Hvor længe bølgen er om at feje over skærmen. */
	private static final long BOELGE_TID = 3500;

	private static boolean aktiv;
	private static int trin;
	private static int antal;
	private static long boelgeStart = -1;
	private static int boelgeIndeks = -1;

	/** Hvornår den aktuelle opgave dukkede op (til glid-ind-animationen). */
	static long nyOpgave;
	/** Hvornår tælleren sidst steg (til et lille blink). */
	static long sidsteFremskridt;

	static long nu() {
		return System.nanoTime() / 1_000_000L;
	}

	static void modtag(TilstandPayload besked) {
		boolean foerste = !aktiv;
		boolean skiftet = foerste || besked.trin() != trin;
		Opgave foer = Udfordringer.hent(trin);

		if (!skiftet && besked.antal() > antal) {
			sidsteFremskridt = nu();
		}

		aktiv = true;
		trin = besked.trin();
		antal = besked.antal();

		if (skiftet) {
			nyOpgave = nu();
		}

		switch (besked.haendelse()) {
			case TilstandPayload.OPGAVE_KLARET -> Fejring.opgave(foer, Udfordringer.antalFarver(trin - 1));
			case TilstandPayload.FARVE_LAAST_OP -> {
				boelgeIndeks = antalFarver() - 1;
				boelgeStart = nu() + BOELGE_VENT;
				Fejring.farve(boelgeIndeks);
			}
			case TilstandPayload.ALT_KLARET -> Fejring.altKlaret();
			default -> {
				if (skiftet) {
					boelgeStart = -1;
					Fejring.ryd();

					if (foerste && trin == 0) {
						Fejring.velkommen();
					}
				}
			}
		}
	}

	static void nulstil() {
		aktiv = false;
		trin = 0;
		antal = 0;
		boelgeStart = -1;
		Fejring.ryd();
	}

	static boolean aktiv() {
		return aktiv;
	}

	static int trin() {
		return trin;
	}

	static int antal() {
		return antal;
	}

	static int antalFarver() {
		return Udfordringer.antalFarver(trin);
	}

	/** Farven der lige nu bliver afsløret, eller -1. */
	static int boelgeFarve() {
		if (boelgeStart < 0 || nu() - boelgeStart >= BOELGE_TID) {
			return -1;
		}

		return boelgeIndeks;
	}

	static float boelgeFremgang() {
		float t = Math.clamp((nu() - boelgeStart) / (float) BOELGE_TID, 0f, 1f);
		// Blød start og blød landing.
		return t * t * (3 - 2 * t);
	}
}
