package com.burgertown.mailbox;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MailboxBlockEntity extends BaseContainerBlockEntity {
	// Hopper-sized inventory: 5 slots, noticeably smaller than a chest.
	private static final int SLOTS = 5;
	// Block event types used to tell clients the open count and the flag state.
	public static final int EVENT_OPEN_COUNT = 1;
	public static final int EVENT_FLAG = 2;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	// Players with the menu open. Spectators are never added, so they don't open the door or change the flag.
	private final Set<ContainerUser> openers = new HashSet<>();
	private int openCount;
	private boolean flagRaised;
	// Whether the mailbox held items when neighbours were last updated.
	private boolean hadItems;
	public final AnimationState doorState = new AnimationState();
	public final AnimationState flagState = new AnimationState();

	public MailboxBlockEntity(BlockPos pos, BlockState state) {
		super(MailboxMod.MAILBOX_BLOCK_ENTITY, pos, state);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.vanilla_plus_mailboxes.mailbox");
	}

	@Override
	public int getContainerSize() {
		return SLOTS;
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (this.getLevel() != null) {
			Containers.dropContents(this.getLevel(), pos, this);
		}
		super.preRemoveSideEffects(pos, state);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new HopperMenu(containerId, inventory, this);
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putBoolean("FlagRaised", this.flagRaised);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.flagRaised = input.getBooleanOr("FlagRaised", false);
		this.hadItems = this.hasItems();
	}

	@Override
	public void startOpen(ContainerUser user) {
		if (isSpectator(user)) {
			return;
		}
		this.openers.add(user);
		this.updateOpenCount();
	}

	@Override
	public void stopOpen(ContainerUser user) {
		if (this.openers.remove(user)) {
			this.updateOpenCount();
		}
	}

	private void updateOpenCount() {
		this.openCount = this.openers.size();
		if (this.openCount == 0) {
			// The flag only changes when the mailbox is closed.
			this.flagRaised = this.hasItems();
			this.setChanged();
		}
		this.signalOpenCount();
	}

	private static boolean isSpectator(ContainerUser user) {
		return user.getLivingEntity() instanceof Player player && player.isSpectator();
	}

	// Closes every open menu. Used before the block is swapped so no player keeps a stale reference.
	public void closeOpenMenus() {
		for (ContainerUser user : List.copyOf(this.openers)) {
			if (user.getLivingEntity() instanceof ServerPlayer player) {
				player.closeContainer();
			}
		}
	}

	// Sends the open count (event 1) and the flag state (event 2) to clients. Each is a single byte on the wire,
	// so the count is capped at 255. Clients only need to know whether anyone has it open.
	private void signalOpenCount() {
		if (this.level != null && !this.level.isClientSide()) {
			var block = this.getBlockState().getBlock();
			this.level.blockEvent(this.worldPosition, block, EVENT_OPEN_COUNT, Math.min(this.openCount, 255));
			this.level.blockEvent(this.worldPosition, block, EVENT_FLAG, this.flagRaised ? 1 : 0);
		}
	}

	public NonNullList<ItemStack> takeItems() {
		NonNullList<ItemStack> taken = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		for (int i = 0; i < SLOTS; i++) {
			taken.set(i, this.items.get(i).copy());
		}
		this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		return taken;
	}

	public void setOpenCountFromServer(int openCount) {
		this.openCount = openCount;
	}

	public void setFlagFromServer(boolean flagRaised) {
		this.flagRaised = flagRaised;
	}

	public boolean isOpen() {
		return this.openCount > 0;
	}

	public boolean isFlagRaised() {
		return this.flagRaised;
	}

	public boolean hasItems() {
		for (ItemStack stack : this.items) {
			if (!stack.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (this.level != null && !this.level.isClientSide() && this.hasItems() != this.hadItems) {
			this.refreshPower();
		}
	}

	// Redstone output only depends on whether the mailbox holds items, so neighbours only need updating when that flips.
	public void refreshPower() {
		this.hadItems = this.hasItems();
		if (this.level != null && !this.level.isClientSide()) {
			this.level.updateNeighborsAt(this.worldPosition.below(), this.getBlockState().getBlock());
			this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
		}
	}

	// Clients only need the flag state for rendering. Items, the lock, and the custom name stay on the server,
	// so they aren't sent to every player in range with each chunk.
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("FlagRaised", this.flagRaised);
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
