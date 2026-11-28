package dk.graaverden;

/** Farverne i den rækkefølge de låses op. Hvid, sort og grå er altid synlige. */
public enum Farve {
	BRUN("Brun", 0xFF8B5A2B),
	PINK("Pink", 0xFFFF7EB6),
	LILLA("Lilla", 0xFFA24BE0),
	ORANGE("Orange", 0xFFFF8C1A),
	GUL("Gul", 0xFFFFD93D),
	ROED("Rød", 0xFFE5383B),
	BLAA("Blå", 0xFF3D8BFF),
	GROEN("Grøn", 0xFF4CC94F);

	public final String navn;
	public final int argb;

	Farve(String navn, int argb) {
		this.navn = navn;
		this.argb = argb;
	}
}
