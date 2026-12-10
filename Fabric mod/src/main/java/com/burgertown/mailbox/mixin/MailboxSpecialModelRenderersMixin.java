package com.burgertown.mailbox.mixin;

import com.burgertown.mailbox.MailboxMod;
import com.burgertown.mailbox.client.MailboxDoorItemRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpecialModelRenderers.class)
public abstract class MailboxSpecialModelRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void burgertown$registerMailboxDoorRenderer(
		WritableRegistry<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> registry,
		CallbackInfo ci
	) {
		Registry.register(registry, MailboxMod.id("mailbox_door"), MailboxDoorItemRenderer.Unbaked.MAP_CODEC);
	}
}
