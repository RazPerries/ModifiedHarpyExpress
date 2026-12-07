package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

public class PlayerInstinctComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<PlayerInstinctComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("instinct"), PlayerInstinctComponent.class);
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

    public int Long_Distance = 80;
    public int Short_Distance = 40;

    public int ticksSinceLastUse = 0;
    public boolean isInstinctActive = false;

    public PlayerInstinctComponent(PlayerEntity player) {this.player = player;}

    public void sync() {KEY.sync(this.player);}

    public void reset() {
        this.instinctCharge = this.MAX_CHARGE;
        this.ticksSinceLastUse = 0;
        this.isInstinctActive = false;
        this.sync();
    }

    @Override
    public void serverTick() {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(this.player.getWorld());
        if (gameWorldComponent.isRunning() && this.ticksSinceLastUse > -1) {

            // If Instinct is active
            if (this.isInstinctActive) {
                // If Instinct is pressed, remove initial drain
                if (this.ticksSinceLastUse > 0) {
                    this.instinctCharge = Math.max(0, this.instinctCharge - this.getINITIAL_DRAIN());
                    this.ticksSinceLastUse = 0;
                }
                // Drain Instinct
                this.instinctCharge -= this.getHOLD_DRAIN_PER_SECOND() / 20f;
            }

            // If instinct is inactive
            if (!this.isInstinctActive) {
                this.ticksSinceLastUse++;

                if (this.instinctCharge < this.getMAX_CHARGE() && this.ticksSinceLastUse > RECHARGE_DELAY_TICKS) {
                    this.instinctCharge = Math.min(this.getMAX_CHARGE(), this.instinctCharge + (this.getRECHARGE_PER_SECOND() / 20f));
                }
            }
            this.sync();
        }
    }

    public float getInstinctChargePercent() {return this.instinctCharge / getMAX_CHARGE();}

    public float getCharge() {return this.instinctCharge;}

    public void setInstinctCharge(float charge) {
        this.instinctCharge = Math.clamp(charge, 0f, this.getMAX_CHARGE());
        this.sync();
    }

    public float getMAX_CHARGE() {return this.MAX_CHARGE;}

    public float getHOLD_DRAIN_PER_SECOND() {
        if (PlayerPsychoComponent.KEY.get(player).psychoTicks > 0 && PlayerPsychoComponent.KEY.get(player).isGunPsycho) {
            return Math.max(this.HOLD_DRAIN_PER_SECOND * 0.5f, 0);
        }
        return this.HOLD_DRAIN_PER_SECOND;}

    public float getRECHARGE_PER_SECOND() {
        if (PlayerOutsideComponent.KEY.get(player).getOutsideTicks() >= GameConstants.OUTSIDE_PENALTY_MINOR) return 0;
        return this.RECHARGE_PER_SECOND;
    }

    public float getINITIAL_DRAIN() {return this.INITIAL_DRAIN;}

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