package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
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

    public float instinctCharge = 100.0f;
    public float ACTIVATION_THRESHOLD = 10.0f;
    public int RECHARGE_DELAY_TICKS = 60;
    public float TASK_INSTINCT_REGEN = 15.0f;

    public float MAX_CHARGE = 100.0f;
    public float INITIAL_DRAIN = 3.0f;
    public float HOLD_DRAIN_PER_SECOND = 0.8f;
    public float RECHARGE_PER_SECOND = 0.5f;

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
        this.instinctCharge = getMAX_CHARGE();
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

        if (this.ticksSinceLastUse >= RECHARGE_DELAY_TICKS && this.instinctCharge < getMAX_CHARGE()) {
            this.instinctCharge = Math.min(getMAX_CHARGE(), this.instinctCharge + (getRECHARGE_PER_SECOND() / 20f));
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
            this.instinctCharge = Math.max(0, this.instinctCharge - getINITIAL_DRAIN());
            this.INSTINCT_ACTIVE = true;
            this.ticksSinceLastUse = 0;
            this.sync();
        }
    }

    public void onInstinctHeld() {
        this.currentCase = InstinctCase.HOLD;
        if (!this.INSTINCT_ACTIVE && hasActivationCharge()) {
            this.instinctCharge = Math.max(0, this.instinctCharge - getINITIAL_DRAIN());
            this.INSTINCT_ACTIVE = true;
        }

        if (this.INSTINCT_ACTIVE) {
            this.instinctCharge -= getHOLD_DRAIN_PER_SECOND() / 20f;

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

    public float getInstinctChargePercent() {return this.instinctCharge / getMAX_CHARGE();}

    public float getCharge() {return this.instinctCharge;}

    public boolean hasActivationCharge() {return this.instinctCharge >= ACTIVATION_THRESHOLD;}

    public boolean isINSTINCT_ACTIVE() {return this.INSTINCT_ACTIVE;}

    public InstinctCase getCase() {return this.currentCase;}

    public void setInstinctCharge(float charge) {
        this.instinctCharge = Math.clamp(charge, 0f, this.getMAX_CHARGE());
        this.sync();
    }

    public float getMAX_CHARGE() {
        return this.MAX_CHARGE;
    }

    public float getHOLD_DRAIN_PER_SECOND() {
        return this.HOLD_DRAIN_PER_SECOND;
    }

    public float getRECHARGE_PER_SECOND() {
        return this.RECHARGE_PER_SECOND;
    }

    public float getINITIAL_DRAIN() {
        return this.INITIAL_DRAIN;
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putFloat("instinctCharge", this.instinctCharge);
        tag.putInt("ticksSinceLastUse", this.ticksSinceLastUse);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.instinctCharge = tag.contains("instinctCharge") ? tag.getFloat("instinctCharge") : getMAX_CHARGE();
        this.ticksSinceLastUse = tag.contains("ticksSinceLastUse") ? tag.getInt("ticksSinceLastUse") : 0;
    }
}