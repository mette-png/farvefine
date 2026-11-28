package dk.graaverden.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dk.graaverden.client.Farvefilter;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.memory.ObjectPool;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow
	@org.spongepowered.asm.mixin.Final
	private ObjectPool pool;

	/** Når hele billedet (verden og brugerflade) er tegnet, lægges farvefilteret ovenpå. */
	@Inject(method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V", at = @At("TAIL"))
	private void graaverden$filtrer(RenderTickCounter tickCounter, boolean tick, CallbackInfo info) {
		Farvefilter.anvend(this.pool);
	}
}
