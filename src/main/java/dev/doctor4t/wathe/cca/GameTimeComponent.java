package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

public class GameTimeComponent implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<GameTimeComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("time"), GameTimeComponent.class);
    public final World world;
    public int resetTime;
    public int time;
    public int elaspedTime;

    public GameTimeComponent(World world) {
        this.world = world;
    }

    public void sync() {
        KEY.sync(this.world);
    }

    public void reset() {
        this.setTime(this.resetTime);
        this.elaspedTime = 0;
    }

    @Override
    public void tick() {
        if (!GameWorldComponent.KEY.get(this.world).isRunning()) return;
        this.elaspedTime++;
        if (this.time <= 0) return;
        this.time--;
        if (this.time % 400 == 0) this.sync();
    }

    public boolean hasTime() {
        return this.time > 0;
    }

    public int getTime() {
        return this.time;
    }

    public int getElaspedTime() {return this.elaspedTime;}

    public void addTime(int time) {
        this.setTime(this.time + time);
    }

    public void setResetTime(int time) {
        this.resetTime = time;
    }

    public void setTime(int time) {
        this.time = time;
        this.sync();
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("resetTime", this.resetTime);
        tag.putInt("time", this.time);
        tag.putInt("elaspedTime", this.elaspedTime);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.resetTime = tag.getInt("resetTime");
        this.time = tag.getInt("time");
        this.elaspedTime = tag.getInt("elaspedTime");
    }
}