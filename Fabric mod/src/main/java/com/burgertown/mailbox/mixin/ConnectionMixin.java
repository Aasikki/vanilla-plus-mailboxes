package com.burgertown.mailbox.mixin;

import com.burgertown.mailbox.MailboxSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import io.netty.channel.ChannelFutureListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Servers without the mod can't decode mailbox items, so the client must not send them.
// All three send overloads are covered, so no path skips the check.
@Mixin(Connection.class)
public abstract class ConnectionMixin {
	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
	private void burgertown$send(Packet<?> packet, CallbackInfo ci) {
		burgertown$blockUnsupportedMailboxItems(packet, ci);
	}

	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V", at = @At("HEAD"), cancellable = true)
	private void burgertown$send(Packet<?> packet, ChannelFutureListener listener, CallbackInfo ci) {
		burgertown$blockUnsupportedMailboxItems(packet, ci);
	}

	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("HEAD"), cancellable = true)
	private void burgertown$send(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
		burgertown$blockUnsupportedMailboxItems(packet, ci);
	}

	private static void burgertown$blockUnsupportedMailboxItems(Packet<?> packet, CallbackInfo ci) {
		if (packet instanceof ServerboundSetCreativeModeSlotPacket slot
			&& !MailboxSupport.isSupported()
			&& MailboxSupport.containsMailboxItem(slot.itemStack())) {
			ci.cancel();
			Minecraft minecraft = Minecraft.getInstance();
			minecraft.execute(() -> {
				if (minecraft.player != null) {
					minecraft.player.sendSystemMessage(Component.literal(MailboxSupport.UNSUPPORTED_MESSAGE));
				}
			});
		}
	}
}
