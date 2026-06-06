package dev.doctor4t.wathe.item;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.entity.ClueEntity;
import dev.doctor4t.wathe.index.WatheEntities;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class ClueItem extends Item implements AdventureUsable {
    public ClueItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(@NotNull World world, PlayerEntity user, Hand hand) {
        if (!user.isCreative() && user.isSneaking()) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(world);
            if (gameWorldComponent.canUseKillerFeatures(user)) {
                if (user.getStackInHand(Hand.MAIN_HAND).isOf(WatheItems.CLUE) && user.getStackInHand(Hand.MAIN_HAND).getCount() >= 8) {
                    PlayerShopComponent playerShopComponent = PlayerShopComponent.KEY.get(user);
                    playerShopComponent.addToBalance(75);
                    user.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(8, user);
                }
            } else if (gameWorldComponent.isInnocent(user)) {
                if (user.getStackInHand(Hand.MAIN_HAND).isOf(WatheItems.CLUE) && user.getStackInHand(Hand.MAIN_HAND).getCount() >= 16) {
                    user.giveItemStack(WatheItems.EMERGENCY_REVOLVER.getDefaultStack());
                    user.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(16, user);
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }

    @Override
    public ActionResult useOnBlock(@NotNull ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResult.PASS;
        World world = player.getWorld();
        if (world.isClient) return ActionResult.PASS;
        if (player.isCreative()) {
            ClueEntity clue = WatheEntities.CLUE.create(world);

            if (clue == null) return ActionResult.PASS;

            switch (context.getSide()) {
                case DOWN -> {
                    return ActionResult.PASS;
                }
                case UP -> clue.setYaw(player.getHeadYaw());
                case NORTH, SOUTH, WEST, EAST -> clue.setYaw(180f + (world.random.nextFloat() - .5f) * 30f);
            }

            Direction side = context.getSide();
            clue.setDirection(side);
            Vec3d hitPos = context.getHitPos().add(context.getHitPos().subtract(player.getEyePos()).normalize().multiply(-.01f)).subtract(0, clue.getHeight() / 2f, 0);
            clue.setPosition(hitPos.getX(), hitPos.getY(), hitPos.getZ());
            world.spawnEntity(clue);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}