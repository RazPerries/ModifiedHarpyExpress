package dev.doctor4t.wathe.item;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.block.AshTrayBlock;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheParticles;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SmokingItem extends Item {

    public SmokingItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 60;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.NONE;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        if (!world.isClient) {
            if (!user.getItemCooldownManager().isCoolingDown(this)) {
                if (Wathe.isSkyVisibleAdjacent(user)) {
                    user.setCurrentHand(hand);
                    return TypedActionResult.consume(itemStack);
                }
                BlockPos playerPos = user.getBlockPos();
                for (Direction direction : Direction.values()) {
                    BlockPos neighborPos = playerPos.offset(direction);

                    if ((user.getWorld().getBlockState(neighborPos).getBlock() instanceof AshTrayBlock)
                            || (user.getWorld().getBlockState(neighborPos.add(0, 1, 0)).getBlock() instanceof AshTrayBlock)
                            || (user.getWorld().getBlockState(neighborPos.add(0, -1, 0)).getBlock() instanceof AshTrayBlock)) {
                        user.setCurrentHand(hand);
                        return TypedActionResult.consume(itemStack);
                    }
                }
            }
        }
        return TypedActionResult.pass(itemStack);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        super.finishUsing(stack, world, user);
        if (!world.isClient) {
            if (user instanceof PlayerEntity playerEntity) {
                if (GameFunctions.isPlayerAliveAndSurvival(playerEntity)) {
                    playerEntity.getItemCooldownManager().set(this, GameConstants.ITEM_COOLDOWNS.getOrDefault(this, 0));
                    if (stack.getDamage() >= stack.getMaxDamage()-1) stack.decrement(1);
                    else stack.damage(1, playerEntity, EquipmentSlot.MAINHAND);
                }
                PlayerMoodComponent.KEY.get(playerEntity).smokeCount();

                Vec3d userLook = playerEntity.getRotationVector();
                Vec3d facePos = playerEntity.getEyePos();
                facePos.add(userLook.x * 0.6, 0, userLook.z * 0.6);

                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(WatheParticles.SMOKING_SMOKE, facePos.x, facePos.y - 0.12, facePos.z, 0, userLook.x, userLook.y, userLook.z, 1);
                }
            }
        }
        return stack;
    }
}
