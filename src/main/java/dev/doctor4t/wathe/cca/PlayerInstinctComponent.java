package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.util.InstinctUseC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

public class PlayerInstinctComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<PlayerInstinctComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("instinct"), PlayerInstinctComponent.class);

    public enum InstinctCase {PRESS, HOLD, RELEASE}

    private final PlayerEntity player;
    private float instinctCharge = 100.0f;
    private static final float MAX_CHARGE = 100.0f;
    private static final float ACTIVATION_THRESHOLD = 10.0f;
    private static final float INITIAL_DRAIN = 3.0f;
    private static final float HOLD_DRAIN_PER_SECOND = 0.8f;
    private static final float RECHARGE_PER_SECOND = 0.5f;
    private static final int RECHARGE_DELAY_TICKS = 60;
    public static final float TASK_INSTINCT_REGEN = 15.0f;

    public float High_Threshold = 0.70f;
    public float Mid_Threshold = 0.40f;
    public float Low_Threshold = 0.10f;
    public float No_Threshold = 0.0f;

    private int ticksSinceLastUse = 0;
    private boolean INSTINCT_ACTIVE = false;
    private InstinctCase currentCase = InstinctCase.RELEASE;

    public PlayerInstinctComponent(PlayerEntity player) {this.player = player;}

    public void sync() {KEY.sync(this.player);}

    public void reset() {
        this.instinctCharge = MAX_CHARGE;
        this.ticksSinceLastUse = 0;
        this.currentCase = InstinctCase.RELEASE;
        this.INSTINCT_ACTIVE = false;
        this.sync();
    }

    @Override
    public void serverTick() {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(this.player.getWorld());

        if (!gameWorldComponent.isRunning()) return;

        boolean shouldSync = false;

        this.ticksSinceLastUse++;

        if (this.ticksSinceLastUse >= RECHARGE_DELAY_TICKS && this.instinctCharge < MAX_CHARGE) {
            this.instinctCharge = Math.min(MAX_CHARGE, this.instinctCharge + (RECHARGE_PER_SECOND / 20f));
            shouldSync = true;
        }

        if (shouldSync) {
            this.sync();
        }
    }

    public void onInstinctPressed() {
        this.currentCase = InstinctCase.PRESS;
        if (this.instinctCharge <= 10) {
            this.player.sendMessage(Text.literal("You must have over 10% instinct to use.").formatted(Formatting.DARK_RED), true);
        }
        if (hasActivationCharge()) {
            this.instinctCharge = Math.max(0, this.instinctCharge - INITIAL_DRAIN);
            this.INSTINCT_ACTIVE = true;
            this.ticksSinceLastUse = 0;
            this.sync();
        }
    }

    public void onInstinctHeld() {
        this.currentCase = InstinctCase.HOLD;
        if (!this.INSTINCT_ACTIVE && hasActivationCharge()) {
            this.instinctCharge = Math.max(0, this.instinctCharge - INITIAL_DRAIN);
            this.INSTINCT_ACTIVE = true;
        }

        if (this.INSTINCT_ACTIVE) {
            this.instinctCharge -= HOLD_DRAIN_PER_SECOND / 20f;

            if (this.instinctCharge <= 0) {
                this.INSTINCT_ACTIVE = false;
                this.instinctCharge = 0;
            }
        }

        this.ticksSinceLastUse = 0;
        this.sync();
    }

    public void onInstinctReleased() {
        this.currentCase = InstinctCase.RELEASE;
        this.INSTINCT_ACTIVE = false;
        this.ticksSinceLastUse = 0;
        this.sync();
    }

    public float getInstinctChargePercent() {return this.instinctCharge / MAX_CHARGE;}

    public float getCharge() {return this.instinctCharge;}

    public boolean hasActivationCharge() {return this.instinctCharge >= ACTIVATION_THRESHOLD;}

    public boolean isINSTINCT_ACTIVE() {return this.INSTINCT_ACTIVE;}

    public InstinctCase getCase() {return this.currentCase;}

    public void setInstinctCharge(float charge) {
        this.instinctCharge = Math.clamp(charge, 0f, MAX_CHARGE);
        this.sync();
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putFloat("instinctCharge", this.instinctCharge);
        tag.putInt("ticksSinceLastUse", this.ticksSinceLastUse);
        tag.putBoolean("INSTINCT_ACTIVE", this.INSTINCT_ACTIVE);
        tag.putString("currentCase", this.currentCase.name());
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.instinctCharge = tag.contains("instinctCharge") ? tag.getFloat("instinctCharge") : MAX_CHARGE;
        this.ticksSinceLastUse = tag.contains("ticksSinceLastUse") ? tag.getInt("ticksSinceLastUse") : 0;
        this.INSTINCT_ACTIVE = tag.contains("INSTINCT_ACTIVE") ? tag.getBoolean("INSTINCT_ACTIVE") : false;
        if (tag.contains("currentCase")) {
            try {
                this.currentCase = InstinctCase.valueOf(tag.getString("currentCase"));
            } catch (IllegalArgumentException e) {
                this.currentCase = InstinctCase.RELEASE;
            }
        } else {
            this.currentCase = InstinctCase.RELEASE;
        }
    }
}