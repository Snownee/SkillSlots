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

@KiwiPacket
public record CStartUsingPacket(byte index) implements CustomPacketPayload {
	public static final Type<CStartUsingPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"start_using"));

	public static void send(int index) {
		KPacketSender.sendToServer(new CStartUsingPacket((byte) index));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<CStartUsingPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, CStartUsingPacket> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.BYTE,
				CStartUsingPacket::index,
				CStartUsingPacket::new);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CStartUsingPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(CStartUsingPacket packet, PayloadContext context) {
			context.execute(() -> {
				SkillSlotsHandler handler = SkillSlotsHandler.of(context.serverPlayer());
				if (handler.canUseSlot(packet.index())) {
					handler.startUsing(packet.index());
				}
			});
		}
	}
}
