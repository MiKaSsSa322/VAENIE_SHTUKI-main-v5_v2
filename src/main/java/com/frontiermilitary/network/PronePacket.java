package com.frontiermilitary.network;

import com.frontiermilitary.prone.ProneHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок лёг или встал. */
public class PronePacket {
    private final boolean prone;

    public PronePacket(boolean prone) {
        this.prone = prone;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(prone);
    }

    public static PronePacket decode(FriendlyByteBuf buf) {
        return new PronePacket(buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                ProneHandler.set(player, prone);
            }
        });
        context.setPacketHandled(true);
    }
}
