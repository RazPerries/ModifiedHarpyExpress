package dev.doctor4t.wathe.util;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

public record InstinctUseC2SPayload(InstinctAction action) implements CustomPayload {
    public static final Id<InstinctUseC2SPayload> ID = new Id<>(Wathe.id("instinct_use_c2s"));
    public static final PacketCodec<PacketByteBuf, InstinctUseC2SPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING.xmap(InstinctAction::valueOf, InstinctAction::name),
            InstinctUseC2SPayload::action,
            InstinctUseC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public enum InstinctAction {
        PRESS,
        HOLD,
        RELEASE
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<InstinctUseC2SPayload> {
        @Override
        public void receive(@NotNull InstinctUseC2SPayload payload, ServerPlayNetworking.@NotNull Context context) {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                PlayerInstinctComponent component = PlayerInstinctComponent.KEY.get(player);

                switch (payload.action()) {
                    case PRESS -> component.onInstinctPressed();
                    case HOLD -> component.onInstinctHeld();
                    case RELEASE -> component.onInstinctReleased();
                }
            });
        }
    }
}