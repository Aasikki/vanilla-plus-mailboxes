package com.burgertown.mailbox.mixin;

import com.burgertown.mailbox.MailboxMod;
import com.burgertown.mailbox.client.MailboxRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderers.class)
public abstract class MailboxBlockEntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void burgertown$registerMailboxRenderer(
		WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
		CallbackInfo ci
	) {
		BlockEntityRenderers.register(registry, MailboxMod.MAILBOX_BLOCK_ENTITY, context -> new MailboxRenderer());
	}
}
