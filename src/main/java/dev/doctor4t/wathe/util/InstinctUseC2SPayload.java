package dev.doctor4t.wathe.util;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record InstinctUseC2SPayload(boolean isInstinctActive) implements CustomPayload {
    public static final Id<InstinctUseC2SPayload> ID = new Id<>(Wathe.id("instinct_use_c2s"));
    public static final PacketCodec<PacketByteBuf, InstinctUseC2SPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL,
            InstinctUseC2SPayload::isInstinctActive,
            InstinctUseC2SPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }


    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<InstinctUseC2SPayload> {
        @Override
        public void receive(@NotNull InstinctUseC2SPayload payload, ServerPlayNetworking.@NotNull Context context) {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                PlayerInstinctComponent instinctComponent = PlayerInstinctComponent.KEY.get(player);
                instinctComponent.isInstinctActive = payload.isInstinctActive;
            });
        }
    }
}