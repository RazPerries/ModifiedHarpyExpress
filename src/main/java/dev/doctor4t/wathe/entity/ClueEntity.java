package dev.doctor4t.wathe.entity;

import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ClueEntity extends Entity {
    private static final TrackedData<Integer> DIRECTION = DataTracker.registerData(ClueEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> isInteractable = DataTracker.registerData(ClueEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public int minCooldown = 40;
    public int maxCooldown = 60;
    public int cooldownTicks = 0;

    public ClueEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        } if (this.cooldownTicks <= 0 && !this.canBePickedUp()) {
            this.setInteractionStatus(true);
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.getWorld().isClient) return ActionResult.PASS;

        if (player.isCreative() && player.getStackInHand(Hand.MAIN_HAND).isEmpty()) {
            player.sendMessage(Text.literal("Yeeted Clue."), true);
            this.discard();
            return ActionResult.SUCCESS;
        }

        if (GameFunctions.isPlayerAliveAndSurvival(player)) {
            if (player.getInventory().count(WatheItems.CLUE) >= 16) {
                player.sendMessage(Text.literal("You cannot hold onto anymore clues."), true);
                return ActionResult.PASS;
            } else {
                if (player.getStackInHand(Hand.MAIN_HAND).isEmpty() && this.canBePickedUp()) {
                    this.clueCollected();
                    player.giveItemStack(WatheItems.CLUE.getDefaultStack());
                    return ActionResult.SUCCESS;
                }
            }
        }
        return ActionResult.PASS;
    }

    public void clueCollected() {
        this.setInteractionStatus(false);
        this.cooldownTicks = this.getWorld().getRandom().nextBetween(minCooldown, maxCooldown);
    }

    public boolean canBePickedUp() {
        return this.dataTracker.get(isInteractable);
    }

    public void setInteractionStatus(boolean check) {
        this.dataTracker.set(isInteractable, check);
    }

    @Override
    public boolean canHit() {
        return true;
    }

    public @NotNull Direction getDirection() {
        return Direction.values()[this.dataTracker.get(DIRECTION)];
    }

    public void setDirection(@NotNull Direction direction) {
        this.dataTracker.set(DIRECTION, direction.getId());
    }

    @Override
    protected void initDataTracker(DataTracker.@NotNull Builder builder) {
        builder.add(DIRECTION, Direction.NORTH.getId());
        builder.add(isInteractable, false);
    }

    @Override
    protected void writeCustomDataToNbt(@NotNull NbtCompound nbt) {
        nbt.putInt("Direction", this.dataTracker.get(DIRECTION));
        nbt.putBoolean("isInteractable", this.dataTracker.get(isInteractable));
        nbt.putInt("cooldownTicks", this.cooldownTicks);
    }

    @Override
    protected void readCustomDataFromNbt(@NotNull NbtCompound nbt) {
        if (nbt.contains("Direction")) this.dataTracker.set(DIRECTION, nbt.getInt("Direction"));
        if (nbt.contains("isInteractable")) this.dataTracker.set(isInteractable, nbt.getBoolean("isInteractable"));
        this.cooldownTicks = nbt.contains("cooldownTicks") ? nbt.getInt("cooldownTicks") : 0;
    }
}