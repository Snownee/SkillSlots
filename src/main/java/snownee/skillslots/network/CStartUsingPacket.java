package snownee.skillslots.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsHandler;

/**
 * Starts the use of a skill slot, or asks to cancel it when {@code abort} is set. The server is the only
 * side that changes the use state, so a client that interrupts the use only reports it here and cancels
 * locally once {@link SAbortUsingPacket} comes back.
 */
@KiwiPacket
public record CStartUsingPacket(byte index, boolean abort) implements CustomPacketPayload {
	public static final Type<CStartUsingPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"start_using"));

	public static void send(int index) {
		KPacketSender.sendToServer(new CStartUsingPacket((byte) index, false));
	}

	public static void sendAbort(int index) {
		KPacketSender.sendToServer(new CStartUsingPacket((byte) index, true));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<CStartUsingPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, CStartUsingPacket> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.BYTE,
				CStartUsingPacket::index,
				ByteBufCodecs.BOOL,
				CStartUsingPacket::abort,
				CStartUsingPacket::new);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CStartUsingPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(CStartUsingPacket packet, PayloadContext context) {
			context.execute(() -> {
				SkillSlotsHandler handler = SkillSlotsHandler.of(context.serverPlayer());
				if (packet.abort()) {
					if (handler.useIndex == packet.index() && handler.useIndex != -1) {
						handler.abortUsing();
						SAbortUsingPacket.send(context.serverPlayer());
					}
				} else if (handler.canUseSlot(packet.index())) {
					handler.startUsing(packet.index());
				}
			});
		}
	}
}
