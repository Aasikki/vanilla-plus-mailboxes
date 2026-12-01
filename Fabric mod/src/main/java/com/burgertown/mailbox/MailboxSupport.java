package com.burgertown.mailbox;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public final class MailboxSupport {
	public static final String UNSUPPORTED_MESSAGE = "The Vanilla+ Mailboxes mod is not installed on this server, so the mailbox is disabled.";

	// Read from the network thread and the render/game thread, so it must be visible across threads.
	private static volatile boolean serverHasMod;

	private MailboxSupport() {
	}

	public static boolean isSupported() {
		return serverHasMod;
	}

	public static void setServerHasMod(boolean supported) {
		serverHasMod = supported;
	}

	public static boolean isMailboxItem(ItemStack stack) {
		return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof MailboxBlock;
	}

	// True if the stack is a mailbox or holds one inside a shulker box or bundle.
	public static boolean containsMailboxItem(ItemStack stack) {
		if (isMailboxItem(stack)) {
			return true;
		}
		ItemContainerContents container = stack.get(DataComponents.CONTAINER);
		if (container != null && container.itemCopies().anyMatch(MailboxSupport::isMailboxItem)) {
			return true;
		}
		BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
		return bundle != null && bundle.itemCopies().anyMatch(MailboxSupport::isMailboxItem);
	}
}
