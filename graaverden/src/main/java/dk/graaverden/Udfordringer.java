package dk.graaverden;

import static dk.graaverden.Opgave.andet;
import static dk.graaverden.Opgave.brug;
import static dk.graaverden.Opgave.draeb;
import static dk.graaverden.Opgave.skaf;
import static dk.graaverden.Opgave.skafType;

import java.util.List;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

/**
 * Alle udfordringer. Tre i træk låser en farve op.
 * Ret frit i listerne, men behold præcis tre opgaver pr. runde.
 */
public final class Udfordringer {
	private Udfordringer() {
	}

	public static final int PR_RUNDE = 3;

	private static final List<Opgave> FASTE = List.of(
			// BRUN
			andet("Giv et får et dask", "Det overlever nok. Ét slag er nok.", Opgave.Type.DASK_FAAR, Items.WHITE_WOOL, null),
			skaf("Lav en stenhakke", "Tre cobblestone og to pinde.", Items.STONE_PICKAXE, 1),
			skaf("Skaf jern", "Smelt råjern til en jernbarre.", Items.IRON_INGOT, 1),
			// PINK
			skaf("Malk en ko", "Brug en spand på en ko.", Items.MILK_BUCKET, 1),
			skafType("Find et æg", "Hold øje med hønsene.", Items.EGG, s -> s.isIn(ItemTags.EGGS), 1),
			skaf("Bag en kage", "Mælk, sukker, æg og hvede.", Items.CAKE, 1),
			// LILLA
			brug("Spis råddent kød", "Velbekomme. Undskyld.", Items.ROTTEN_FLESH, 1),
			draeb("Besejr 10 zombier", "De kommer frem om natten.", Items.IRON_SWORD, EntityType.ZOMBIE, 10),
			skaf("Skaf en enderperle", "Kig en enderman i øjnene ... hvis du tør.", Items.ENDER_PEARL, 1),
			// ORANGE
			skaf("Skaf 5 guldbarrer", "Guld findes dybt nede og i badlands.", Items.GOLD_INGOT, 5),
			skaf("Saml 32 redstone", "Grav nær bunden af verden.", Items.REDSTONE, 32),
			skaf("Skaf 3 diamanter", "Prøv omkring Y = -58.", Items.DIAMOND, 3),
			// GUL
			skaf("Lav et fortryllelsesbord", "Obsidian, diamanter og en bog.", Items.ENCHANTING_TABLE, 1),
			andet("Rejs til Nether", "Byg en portal af obsidian.", Opgave.Type.REJS, Items.FLINT_AND_STEEL, "nether"),
			skaf("Skaf 3 blazestave", "Find en Nether-fæstning.", Items.BLAZE_ROD, 3),
			// RØD
			skaf("Skaf en ghasttåre", "Skyd en ghast over fast grund.", Items.GHAST_TEAR, 1),
			draeb("Besejr 5 wither-skeletter", "De vogter Nether-fæstningen.", Items.STONE_SWORD, EntityType.WITHER_SKELETON, 5),
			andet("Find strongholdet", "Følg dine enderøjne og gå derind.", Opgave.Type.BEDRIFT, Items.ENDER_EYE, "story/follow_ender_eye"),
			// BLÅ
			andet("Rejs til The End", "Fyld portalrammen med enderøjne.", Opgave.Type.REJS, Items.END_PORTAL_FRAME, "end"),
			draeb("Besejr 15 endermen", "Her er der nok af dem.", Items.DIAMOND_SWORD, EntityType.ENDERMAN, 15),
			andet("Besejr Enderdragen", "Smadr krystallerne først.", Opgave.Type.BEDRIFT, Items.DRAGON_HEAD, "end/kill_dragon"),
			// GRØN
			skaf("Skaf 4 ancient debris", "Led omkring Y = 15 i Nether.", Items.ANCIENT_DEBRIS, 4),
			draeb("Besejr Witheren", "Tre kranier og soul sand. Held og lykke.", Items.WITHER_SKELETON_SKULL, EntityType.WITHER, 1),
			skaf("Skaf netherite", "Fire netherite scrap og fire guldbarrer.", Items.NETHERITE_INGOT, 1),
			// REGNBUE (bonus)
			skaf("Find en elytra", "Led efter et skib i The End.", Items.ELYTRA, 1),
			skaf("Byg et beacon", "Glas, obsidian og en Nether-stjerne.", Items.BEACON, 1),
			andet("Tag fuld netherite-rustning på", "Hjelm, brystplade, bukser og støvler.", Opgave.Type.RUSTNING, Items.NETHERITE_CHESTPLATE, null)
	);

	public static final int ANTAL_FASTE = FASTE.size();

	/** Opgaven på en given plads. Efter de faste kommer der evige udfordringer, som vokser. */
	public static Opgave hent(int trin) {
		if (trin < ANTAL_FASTE) {
			return FASTE.get(Math.max(0, trin));
		}

		int nr = trin - ANTAL_FASTE;
		int gange = 1 + nr / 8;

		return switch (nr % 8) {
			case 0 -> draeb("Besejr " + 15 * gange + " creepers", "Bevar roen. Og afstanden.", Items.TNT, EntityType.CREEPER, 15 * gange);
			case 1 -> skaf("Saml " + 8 * gange + " diamanter", "Tilbage i minen!", Items.DIAMOND, 8 * gange);
			case 2 -> brug("Spis " + 5 * gange + " småkager", "Du har fortjent det.", Items.COOKIE, 5 * gange);
			case 3 -> draeb("Besejr " + 20 * gange + " skeletter", "Husk et skjold.", Items.BOW, EntityType.SKELETON, 20 * gange);
			case 4 -> skaf("Saml " + 16 * gange + " smaragder", "Handel eller bjergminer.", Items.EMERALD, 16 * gange);
			case 5 -> draeb("Besejr " + 10 * gange + " blazes", "Tag ildmodstand med.", Items.BLAZE_POWDER, EntityType.BLAZE, 10 * gange);
			case 6 -> skaf("Saml " + 32 * gange + " obsidian", "Tålmodighed er en dyd.", Items.OBSIDIAN, 32 * gange);
			default -> skaf("Skaf " + gange + " netheritebarre(r)", "Den ultimative samling.", Items.NETHERITE_INGOT, gange);
		};
	}

	/** Antal farver der er låst op ved et givet trin. */
	public static int antalFarver(int trin) {
		return Math.min(Farve.values().length, trin / PR_RUNDE);
	}
}
