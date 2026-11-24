package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.awt.*;

import static dev.doctor4t.wathe.Wathe.isSkyVisibleAdjacent;

public class PlayerOutsideComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<PlayerOutsideComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("outside"), PlayerOutsideComponent.class);
    private final PlayerEntity player;

    public int outsideTicks;

    public PlayerOutsideComponent(PlayerEntity player) {this.player = player;}

    public void sync() {KEY.sync(this.player);}

    public void reset() {
        this.outsideTicks = 0;
        this.sync();
    }

    @Override
    public void serverTick() {
        if (GameWorldComponent.KEY.get(player.getWorld()).isRunning() && isSkyVisibleAdjacent(this.player)
                && !this.player.isSpectator() && !this.player.isCreative()) {
            if (this.outsideTicks == GameConstants.OUTSIDE_PENALTY_MAJOR) this.player.sendMessage(Text.literal("I'm freezing. I need to go inside now.").withColor(Color.LIGHT_GRAY.getRGB()), true);
            if (this.outsideTicks == GameConstants.OUTSIDE_PENALTY_MINOR) this.player.sendMessage(Text.literal("It's too cold. I feel my mind crumbling.").withColor(Color.LIGHT_GRAY.getRGB()), true);
            if (this.outsideTicks < GameConstants.OUTSIDE_PENALTY_MAXIMUM) {
                this.outsideTicks++;
                this.sync();
            }
        } else {
            if (outsideTicks > 0) {
                this.outsideTicks--;
                this.outsideTicks--;
                if (this.outsideTicks < 0) this.outsideTicks = 0;
            }
        }
    }

    public int getOutsideTicks() {
        return this.outsideTicks;
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("outsideTicks", this.outsideTicks);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.outsideTicks = tag.contains("outsideTicks") ? tag.getInt("outsideTicks") : 0;
    }
}