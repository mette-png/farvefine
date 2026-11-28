package dk.graaverden;

import java.util.function.Predicate;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** En enkelt udfordring. */
public record Opgave(String titel, String tip, Type type, int maal, Item ikon,
		Predicate<ItemStack> ting, EntityType<?> mob, Item brugt, String sted) {

	public enum Type {
		/** Hav tingen i inventaret. */
		SKAF,
		/** Dræb et antal af en bestemt mob. */
		DRAEB,
		/** Spis eller brug en ting. */
		BRUG,
		/** Slå et får. */
		DASK_FAAR,
		/** Vær i en bestemt dimension ("nether" eller "end"). */
		REJS,
		/** Opnå et advancement. */
		BEDRIFT,
		/** Hav hele netherite-rustningen på. */
		RUSTNING
	}

	static Opgave skaf(String titel, String tip, Item item, int antal) {
		return new Opgave(titel, tip, Type.SKAF, antal, item, s -> s.isOf(item), null, null, null);
	}

	static Opgave skafType(String titel, String tip, Item ikon, Predicate<ItemStack> ting, int antal) {
		return new Opgave(titel, tip, Type.SKAF, antal, ikon, ting, null, null, null);
	}

	static Opgave draeb(String titel, String tip, Item ikon, EntityType<?> mob, int antal) {
		return new Opgave(titel, tip, Type.DRAEB, antal, ikon, null, mob, null, null);
	}

	static Opgave brug(String titel, String tip, Item item, int antal) {
		return new Opgave(titel, tip, Type.BRUG, antal, item, null, null, item, null);
	}

	static Opgave andet(String titel, String tip, Type type, Item ikon, String sted) {
		return new Opgave(titel, tip, type, 1, ikon, null, null, null, sted);
	}
}
