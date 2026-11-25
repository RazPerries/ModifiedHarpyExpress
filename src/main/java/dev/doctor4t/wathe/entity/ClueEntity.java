package dev.doctor4t.wathe.entity;

import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.game.GameConstants;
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
    private static final TrackedData<Boolean> ON_COOLDOWN = DataTracker.registerData(ClueEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public final int seed;

    public int minCooldown = 40;
    public int maxCooldown = 60;

    public int cooldownTicks = 0;
    public int selectedCooldown = -1;

    public ClueEntity(EntityType<?> type, World world) {
        super(type, world);
        this.seed = this.random.nextInt();
    }

    @Override
    public void tick() {
        super.tick();

        if (getCooldownCheck()) {
            this.cooldownTicks++;
        }

        if (this.cooldownTicks >= this.selectedCooldown) {
            if (!this.getWorld().isClient) {
            this.setCooldownCheck(false);
                }
        }

        if (WatheClient.isPlayerCreative()) {
            Supplier<Float> randomGiver = () -> (random.nextFloat() - .5f) * .2f;
            if (random.nextFloat() < .1f) {
                this.getWorld().addParticle(ParticleTypes.END_ROD, this.getX() + randomGiver.get(), this.getY() + .2f + randomGiver.get() + this.getHeight() / 2f, this.getZ() + randomGiver.get(), 0, 0, 0);
            }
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

        if (!player.isCreative() && !player.isSpectator()) {
            if (player.getInventory().count(WatheItems.CLUE) >= 16) {
                player.sendMessage(Text.literal("You cannot hold onto anymore clues."), true);
                return ActionResult.PASS;
            } else {
                if (player.getStackInHand(Hand.MAIN_HAND).isEmpty() && !this.getCooldownCheck()) {
                    this.clueCollected();
                    player.giveItemStack(WatheItems.CLUE.getDefaultStack());
                    return ActionResult.SUCCESS;
                }
            }
        }
        return ActionResult.PASS;
    }

    public void clueCollected() {
        this.setCooldownCheck(true);
        this.cooldownTicks = 0;
        this.selectedCooldown = GameConstants.getInTicks(0, random.nextBetween(minCooldown, maxCooldown));
    }

    public boolean getCooldownCheck() {
        return this.dataTracker.get(ON_COOLDOWN);
    }

    public void setCooldownCheck(boolean check) {
        this.dataTracker.set(ON_COOLDOWN, check);
    }

    public void forceCooldownTimer(int min, int max) {
        this.cooldownTicks = GameConstants.getInTicks(0, random.nextBetween(min, max));
        this.setCooldownCheck(true);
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
        builder.add(ON_COOLDOWN, false);
    }

    @Override
    protected void writeCustomDataToNbt(@NotNull NbtCompound nbt) {
        nbt.putInt("Direction", this.dataTracker.get(DIRECTION));
        nbt.putBoolean("onCooldown", this.dataTracker.get(ON_COOLDOWN));
        nbt.putInt("cooldownTicks", this.cooldownTicks);
        nbt.putInt("selectedCooldown", this.selectedCooldown);
    }

    @Override
    protected void readCustomDataFromNbt(@NotNull NbtCompound nbt) {
        if (nbt.contains("Direction")) this.dataTracker.set(DIRECTION, nbt.getInt("Direction"));
        if (nbt.contains("onCooldown")) this.dataTracker.set(ON_COOLDOWN, nbt.getBoolean("onCooldown"));
        this.cooldownTicks = nbt.contains("cooldownTicks") ? nbt.getInt("cooldownTicks") : 0;
        this.selectedCooldown = nbt.contains("selectedCooldown") ? nbt.getInt("selectedCooldown") : -1;
    }
}