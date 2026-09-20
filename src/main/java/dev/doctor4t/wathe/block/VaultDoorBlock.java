package dev.doctor4t.wathe.block;

import dev.doctor4t.wathe.api.event.AllowPlayerOpenLockedDoor;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Supplier;

public class VaultDoorBlock extends SmallDoorBlock {
    public VaultDoorBlock(Supplier<BlockEntityType<SmallDoorBlockEntity>> typeSupplier, Settings settings) {
        super(typeSupplier, settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        BlockPos lowerPos = state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        if (world.getBlockEntity(lowerPos) instanceof SmallDoorBlockEntity entity) {
            if (entity.isBlasted()) {
                if (player.isCreative() && player.isSneaking() && player.getMainHandStack().isEmpty()) {
                    entity.setBlasted(false);
                    player.sendMessage(Text.literal("Unblasted door."), true);
                    return open(state, world, entity, lowerPos);
                }
                return ActionResult.PASS;
            }

            if (player.isCreative() || AllowPlayerOpenLockedDoor.EVENT.invoker().allowOpen(player)) {
                return open(state, world, entity, lowerPos);
            } else {
                boolean requiresKey = !entity.getKeyName().isEmpty();
                boolean jammed = entity.isJammed();
                if (entity.isOpen()) {
                    return open(state, world, entity, lowerPos);
                } else if (requiresKey && !jammed) {
                    if (player.getMainHandStack().isOf(WatheItems.VAULT_KEY)) {
                        LoreComponent lore = player.getMainHandStack().get(DataComponentTypes.LORE);
                        boolean isRightKey = lore != null && !lore.lines().isEmpty() && lore.lines().getFirst().getString().equals(entity.getKeyName());
                        if (isRightKey) {
                            if (isRightKey)
                                world.playSound(null, lowerPos.getX() + .5f, lowerPos.getY() + 1, lowerPos.getZ() + .5f, WatheSounds.ITEM_LOCKPICK_DOOR, SoundCategory.BLOCKS, 1f, 1f);
                            player.getMainHandStack().decrement(1);
                            entity.blast();
                            return open(state, world, entity, lowerPos);
                        } else {
                            if (!world.isClient) {
                                world.playSound(null, lowerPos.getX() + .5f, lowerPos.getY() + 1, lowerPos.getZ() + .5f, WatheSounds.BLOCK_DOOR_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
                                player.sendMessage(Text.translatable("tip.door.requires_different_key"), true);
                            }
                            return ActionResult.FAIL;
                        }
                    }

                    if (!world.isClient) {
                        world.playSound(null, lowerPos.getX() + .5f, lowerPos.getY() + 1, lowerPos.getZ() + .5f, WatheSounds.BLOCK_DOOR_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
                        if (player.getMainHandStack().isOf(WatheItems.CROWBAR)) {
                            player.sendMessage(Text.translatable("tip.door.cannot_be_blasted"), true);
                        } else {
                            player.sendMessage(Text.translatable("tip.door.requires_vault_key"), true);
                        }
                    }
                    return ActionResult.FAIL;
                } else {
                    if (jammed) {
                        if (!world.isClient) {
                            world.playSound(null, lowerPos.getX() + .5f, lowerPos.getY() + 1, lowerPos.getZ() + .5f, WatheSounds.BLOCK_DOOR_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
                            player.sendMessage(Text.translatable("tip.door.jammed"), true);
                        }
                    } else {
                        // open the door freely
                        return open(state, world, entity, lowerPos);
                    }
                }
            }
        }
        return ActionResult.PASS;
    }
}
