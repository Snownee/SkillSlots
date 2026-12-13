package snownee.skillslots.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsHandler;

/**
 * Tells the server that the client cancelled a skill use on its own, e.g. because the player moved.
 */
@KiwiPacket
public class CAbortUsingPacket implements CustomPacketPayload {
	public static final Type<CAbortUsingPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"client_abort_using"));
	public static final CAbortUsingPacket INSTANCE = new CAbortUsingPacket();

	private CAbortUsingPacket() {
	}

	public static void send() {
		KPacketSender.sendToServer(INSTANCE);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<CAbortUsingPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, CAbortUsingPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, CAbortUsingPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(CAbortUsingPacket packet, PayloadContext context) {
			ServerPlayer player = context.serverPlayer();
			context.execute(() -> SkillSlotsHandler.of(player).abortUsing());
		}
	}
}
