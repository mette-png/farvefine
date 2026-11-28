package dk.graaverden;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Sendes fra server til klient, hver gang fremskridtet ændrer sig. */
public record TilstandPayload(int trin, int antal, int haendelse) implements CustomPayload {
	public static final int SYNK = 0;
	public static final int OPGAVE_KLARET = 1;
	public static final int FARVE_LAAST_OP = 2;
	public static final int ALT_KLARET = 3;

	public static final CustomPayload.Id<TilstandPayload> ID =
			new CustomPayload.Id<>(Identifier.of(Graaverden.MOD_ID, "tilstand"));

	public static final PacketCodec<ByteBuf, TilstandPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, TilstandPayload::trin,
			PacketCodecs.VAR_INT, TilstandPayload::antal,
			PacketCodecs.VAR_INT, TilstandPayload::haendelse,
			TilstandPayload::new);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
