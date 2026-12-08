package dev.doctor4t.wathe.item;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.block.AshTrayBlock;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheParticles;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
            if (user instanceof PlayerEntity playerEntity) {
            blowSmoke(playerEntity);
            if (!playerEntity.isCreative()) {
                playerEntity.getItemCooldownManager().set(this, GameConstants.ITEM_COOLDOWNS.getOrDefault(this, 0));
                if (stack.isDamaged()) stack.decrement(1);
                stack.damage(1, playerEntity, EquipmentSlot.MAINHAND);
            }
        }
        return stack;
    }

    public void blowSmoke(PlayerEntity playerEntity) {
        PlayerMoodComponent.KEY.get(playerEntity).smokeCount();
        Vec3d userLook = playerEntity.getRotationVector();
        Vec3d eyePos = playerEntity.getEyePos();
        if (Wathe.isExposedToWind(playerEntity) && GameWorldComponent.KEY.get(playerEntity.getWorld()).isRunning()) playerEntity.getWorld().addParticle(WatheParticles.SMOKING_SMOKE, eyePos.x, eyePos.y, eyePos.z, 4, userLook.y, userLook.z);
        else playerEntity.getWorld().addParticle(WatheParticles.SMOKING_SMOKE, eyePos.x, eyePos.y, eyePos.z, userLook.x, userLook.y, userLook.z);
    }
}
