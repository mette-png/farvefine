package dk.graaverden.client;

import java.util.Arrays;

import dk.graaverden.Graaverden;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.util.Identifier;

/**
 * Styrer shaderen. Den får sine værdier gennem en lillebitte tekstur (16x1 pixels):
 * pixel 0-7 = hvor meget hver farve er låst op, pixel 8 = bølgens fremgang,
 * pixel 9 = hvilken farve bølgen hører til (0 = ingen).
 */
public final class Farvefilter {
	private Farvefilter() {
	}

	private static final Identifier EFFEKT = Identifier.of(Graaverden.MOD_ID, "farver");
	private static final Identifier KONTROL = Identifier.of(Graaverden.MOD_ID, "textures/effect/kontrol.png");

	private static NativeImageBackedTexture tekstur;
	private static final int[] vaerdier = new int[16];
	private static final int[] sendt = new int[16];

	static void opret(MinecraftClient klient) {
		tekstur = new NativeImageBackedTexture("graaverden_kontrol", 16, 1, true);
		klient.getTextureManager().registerTexture(KONTROL, tekstur);
		Arrays.fill(sendt, -1);
	}

	public static void anvend(ObjectAllocator pool) {
		MinecraftClient klient = MinecraftClient.getInstance();

		// Filteret er kun aktivt i en verden, hvor serveren også har modden.
		if (tekstur == null || klient.world == null || !Tilstand.aktiv()) {
			return;
		}

		opdaterKontrol();

		PostEffectProcessor effekt = klient.getShaderLoader().loadPostEffect(EFFEKT, DefaultFramebufferSet.MAIN_ONLY);

		if (effekt != null) {
			effekt.render(klient.getFramebuffer(), pool);
		}
	}

	private static void opdaterKontrol() {
		int antal = Tilstand.antalFarver();
		int boelgeFarve = Tilstand.boelgeFarve();

		for (int i = 0; i < 8; i++) {
			vaerdier[i] = i < antal && i != boelgeFarve ? 255 : 0;
		}

		vaerdier[8] = boelgeFarve < 0 ? 0 : Math.round(Tilstand.boelgeFremgang() * 255);
		vaerdier[9] = boelgeFarve + 1;

		if (Arrays.equals(vaerdier, sendt)) {
			return;
		}

		NativeImage billede = tekstur.getImage();

		for (int x = 0; x < 16; x++) {
			billede.setColorArgb(x, 0, 0xFF000000 | vaerdier[x] << 16);
		}

		tekstur.upload();
		System.arraycopy(vaerdier, 0, sendt, 0, 16);
	}
}
