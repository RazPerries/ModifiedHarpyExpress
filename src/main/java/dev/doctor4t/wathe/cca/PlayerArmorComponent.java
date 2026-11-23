package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

public class PlayerArmorComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<PlayerArmorComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("armor"), PlayerArmorComponent.class);
    private final PlayerEntity player;

    public boolean hasArmorVest;
    public int armorTicks;

    public PlayerArmorComponent(PlayerEntity player) {this.player = player;}

    public void sync() {KEY.sync(this.player);}

    public void reset() {
        this.sync();
        this.hasArmorVest = false;
        this.armorTicks = -1;
        this.sync();
    }

    @Override
    public void serverTick() {
        if (this.armorTicks > 0) {
            this.armorTicks--;
            this.sync();
        }
        if (this.armorTicks == 0) {
            this.armorTicks = -1;
            this.sync();
        }
    }

    public int getArmorTicks(){
        return this.armorTicks;
    }

    public void giveArmorTicks(int ticks) {
        this.armorTicks = ticks;
        this.sync();
    }

    public void protectPlayer() {
        this.armorTicks = 0;
        this.hasArmorVest = false;
        this.sync();
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("armorTicks", this.armorTicks);
        tag.putBoolean("hasArmorVest", this.hasArmorVest);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.armorTicks = tag.contains("armorTicks") ? tag.getInt("armorTicks") : 0;
        this.hasArmorVest = tag.contains("hasArmorVest") && tag.getBoolean("hasArmorVest");
    }
}