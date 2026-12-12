package snownee.skillslots.network;

import java.util.BitSet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.skill.Skill;
import snownee.skillslots.util.ClientProxy;

@KiwiPacket
public final class SSyncSlotsPacket implements CustomPacketPayload {
	public static final Type<SSyncSlotsPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"sync_slots"));

	private final int slots;
	private final ItemStack[] stacks;
	private final float[] progresses;
	private final int chargeIndex;
	private final BitSet toggles;
	private final float acceleration;

	public SSyncSlotsPacket(ServerPlayer player) {
		SkillSlotsHandler handler = SkillSlotsHandler.of(player);
		handler.dirty = false;
		slots = handler.getContainerSize();
		stacks = new ItemStack[slots];
		progresses = new float[slots];
		for (int i = 0; i < slots; i++) {
			stacks[i] = handler.getItem(i).copy();
			progresses[i] = handler.skills.get(i).progress;
		}
		chargeIndex = handler.chargeIndex;
		toggles = (BitSet) handler.toggles.clone();
		acceleration = handler.acceleration;
	}

	private SSyncSlotsPacket(RegistryFriendlyByteBuf buf) {
		slots = buf.readByte();
		stacks = new ItemStack[slots];
		progresses = new float[slots];
		for (int i = 0; i < slots; i++) {
			stacks[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
			progresses[i] = buf.readFloat();
		}
		chargeIndex = buf.readByte();
		toggles = BitSet.valueOf(new byte[]{buf.readByte()});
		acceleration = buf.readFloat();
	}

	private void write(RegistryFriendlyByteBuf buf) {
		buf.writeByte(slots);
		for (int i = 0; i < slots; i++) {
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stacks[i]);
			buf.writeFloat(progresses[i]);
		}
		buf.writeByte(chargeIndex);
		byte toggleBits = 0;
		for (int i = 0; i < SkillSlotsHandler.MAX_SLOTS; i++) {
			if (toggles.get(i)) {
				toggleBits |= (byte) (1 << i);
			}
		}
		buf.writeByte(toggleBits);
		buf.writeFloat(acceleration);
	}

	public static void send(ServerPlayer player) {
		KPacketSender.send(new SSyncSlotsPacket(player), player);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<SSyncSlotsPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, SSyncSlotsPacket> STREAM_CODEC = StreamCodec.of(
				(buf, packet) -> packet.write(buf),
				SSyncSlotsPacket::new);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SSyncSlotsPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(SSyncSlotsPacket packet, PayloadContext context) {
			context.execute(() -> {
				Player player = ClientProxy.getPlayer();
				if (player == null) {
					return;
				}
				SkillSlotsHandler handler = SkillSlotsHandler.of(player);
				handler.setSlots(packet.slots);
				for (int i = 0; i < packet.slots; i++) {
					handler.setItem(i, packet.stacks[i]);
					Skill skill = handler.skills.get(i);
					if (!skill.isEmpty()) {
						skill.progress = packet.progresses[i];
					}
				}
				handler.chargeIndex = packet.chargeIndex;
				handler.toggles = (BitSet) packet.toggles.clone();
				handler.acceleration = packet.acceleration;
			});
		}
	}
}
