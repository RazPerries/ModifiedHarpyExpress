package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

public class PlayerStaminaComponent implements AutoSyncedComponent {
    public static final ComponentKey<PlayerStaminaComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("stamina"), PlayerStaminaComponent.class);
    private final PlayerEntity player;

    public float additionalStamina = 0;
    public float staminaDrain = 1f;
    public float staminaRegeneration = 0.25f;


    public PlayerStaminaComponent(PlayerEntity player) {this.player = player;}

    public void sync() {KEY.sync(this.player);}

    public void reset() {
        this.additionalStamina = 0;
        this.staminaDrain = 1f;
        this.staminaRegeneration = 0.25f;
        this.sync();
    }

    public float getAdditionalStamina() {
        return this.additionalStamina;
    }

    public float getStaminaDrain() {
        if (PlayerPsychoComponent.KEY.get(player).psychoTicks > 0) {
            return Math.max(this.staminaDrain * 0.5f, 0);
        }
        return this.staminaDrain;
    }

    public float getStaminaRegeneration() {
        return this.staminaRegeneration;
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
    }
}