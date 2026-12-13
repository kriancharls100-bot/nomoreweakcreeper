package com.nomoreweakcreeper;

import com.nomoreweakcreeper.client.BlastEffects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.ArrayList;
import java.util.List;

public record BlastPayload(double x, double y, double z, float radius, boolean charged,
                           int aftermathTicks, List<Integer> debris) implements CustomPacketPayload {
    public static final Type<BlastPayload> TYPE = new Type<>(NoMoreWeakCreeper.id("blast"));
    public static final StreamCodec<FriendlyByteBuf, BlastPayload> CODEC =
            CustomPacketPayload.codec(BlastPayload::write, BlastPayload::read);
    private void write(FriendlyByteBuf buf) {
        buf.writeDouble(x); buf.writeDouble(y); buf.writeDouble(z); buf.writeFloat(radius);
        buf.writeBoolean(charged); buf.writeVarInt(aftermathTicks); buf.writeVarInt(debris.size());
        debris.forEach(buf::writeVarInt);
    }
    private static BlastPayload read(FriendlyByteBuf buf) {
        double x = buf.readDouble(), y = buf.readDouble(), z = buf.readDouble();
        float radius = buf.readFloat(); boolean charged = buf.readBoolean();
        int aftermath = buf.readVarInt(); int count = Math.min(buf.readVarInt(), 16);
        List<Integer> debris = new ArrayList<>(count);
        for (int i = 0; i < count; i++) debris.add(buf.readVarInt());
        return new BlastPayload(x, y, z, radius, charged, aftermath, debris);
    }
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> BlastEffects.start(payload));
    }
}
