package com.burgertown.mailbox;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class MailboxClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(HandshakePayload.TYPE, (payload, context) -> MailboxSupport.setServerHasMod(true));

		// Reset when the connection starts rather than on join, so a handshake that arrives first isn't wiped out.
		ClientPlayConnectionEvents.INIT.register((handler, client) -> MailboxSupport.setServerHasMod(false));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> MailboxSupport.setServerHasMod(false));

		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (!world.isClientSide() || MailboxSupport.isSupported()) {
				return InteractionResult.PASS;
			}
			ItemStack stack = player.getItemInHand(hand);
			BlockState state = world.getBlockState(hit.getBlockPos());
			if (MailboxSupport.isMailboxItem(stack) || state.getBlock() instanceof MailboxBlock) {
				player.sendSystemMessage(Component.literal(MailboxSupport.UNSUPPORTED_MESSAGE));
				return InteractionResult.FAIL;
			}
			return InteractionResult.PASS;
		});
	}
}
