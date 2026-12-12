package snownee.skillslots.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.skillslots.SkillSlots;
import snownee.skillslots.SkillSlotsCommonConfig;
import snownee.skillslots.SkillSlotsHandler;
import snownee.skillslots.SkillSlotsModule;
import snownee.skillslots.menu.PlaceMenu;

@KiwiPacket
public class COpenContainerPacket implements CustomPacketPayload {
	public static final Type<COpenContainerPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
			SkillSlots.ID,
			"open_container"));
	public static final COpenContainerPacket INSTANCE = new COpenContainerPacket();

	private COpenContainerPacket() {
	}

	public static void send() {
		KPacketSender.sendToServer(INSTANCE);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static class Handler implements PlayPacketHandler<COpenContainerPacket> {
		public static final StreamCodec<RegistryFriendlyByteBuf, COpenContainerPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, COpenContainerPacket> streamCodec() {
			return STREAM_CODEC;
		}

		@Override
		public void handle(COpenContainerPacket packet, PayloadContext context) {
			if (!SkillSlotsCommonConfig.playerCustomizable) {
				return;
			}
			ServerPlayer sender = context.serverPlayer();
			context.execute(() -> {
				SkillSlotsModule.sync(sender);
				SkillSlotsHandler handler = SkillSlotsHandler.of(sender);
				if (handler.getContainerSize() == 0) {
					sender.displayClientMessage(Component.translatable("msg.skillslots.noSlots"), true);
				} else {
					sender.openMenu(PlaceMenu.ContainerProvider.INSTANCE);
				}
			});
		}
	}
}
