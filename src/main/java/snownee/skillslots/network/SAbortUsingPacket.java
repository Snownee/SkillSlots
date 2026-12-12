package snownee.skillslots.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.client.gui.UseScreen;
import snownee.skillslots.util.ClientProxy;

@KiwiPacket
public class SAbortUsingPacket implements CustomPacketPayload {
	public static final Type<SAbortUsingPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"abort_using"));
	public static final SAbortUsingPacket INSTANCE = new SAbortUsingPacket();

	private SAbortUsingPacket() {
	}

	public static void send(ServerPlayer player) {
		KPacketSender.send(INSTANCE, player);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<SAbortUsingPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, SAbortUsingPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SAbortUsingPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(SAbortUsingPacket packet, PayloadContext context) {
			context.execute(() -> {
				Player player = ClientProxy.getPlayer();
				if (player == null) {
					return;
				}
				SkillSlotsHandler handler = SkillSlotsHandler.of(player);
				handler.abortUsing();
				Minecraft mc = Minecraft.getInstance();
				if (mc.screen instanceof UseScreen) {
					mc.setScreen(null);
				}
			});
		}
	}
}
