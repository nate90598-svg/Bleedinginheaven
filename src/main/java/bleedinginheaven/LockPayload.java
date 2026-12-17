package bleedinginheaven;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record LockPayload(int seconds) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<LockPayload> ID =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(BleedingInHeaven.MOD_ID, "lock"));

	public static final StreamCodec<FriendlyByteBuf, LockPayload> CODEC =
		ByteBufCodecs.VAR_INT.map(LockPayload::new, LockPayload::seconds).cast();

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
