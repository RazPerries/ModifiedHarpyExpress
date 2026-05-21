package dev.doctor4t.wathe.block;

import com.mojang.serialization.MapCodec;
import dev.doctor4t.wathe.block_entity.SecurityItemHolderBlockEntity;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheBlockEntities;
import dev.doctor4t.wathe.index.WatheDataComponentTypes;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.tag.WatheItemTags;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SecurityItemHolderBlock extends BlockWithEntity {
    public static final MapCodec<SecurityItemHolderBlock> CODEC = createCodec(SecurityItemHolderBlock::new);

    public SecurityItemHolderBlock(Settings settings) {super(settings);}

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SecurityItemHolderBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
        return this.getShape(state);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return this.getShape(state);
    }

    protected VoxelShape getShape(BlockState state) {
        return createCuboidShape(0, 0, 0, 16, 2, 16);
    }

    @Override
    protected ActionResult onUse(BlockState state, @NotNull World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(world.getBlockEntity(pos) instanceof SecurityItemHolderBlockEntity blockEntity)) return ActionResult.PASS;

        boolean isWhiteListed = blockEntity.getWhitelist().isEmpty();

        if (player.isCreative()) {
            ItemStack heldItem = player.getStackInHand(Hand.MAIN_HAND);
            if (!heldItem.isEmpty()) {
                blockEntity.addItem(heldItem);
                return ActionResult.SUCCESS;
            }
        }

        // If Security Item Holder is Whitelisted to Specific Roles
        if (!isWhiteListed) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());
            switch (blockEntity.getWhitelist().toLowerCase()) {
                case "killer":
                    if (gameWorldComponent.canUseKillerFeatures(player)) isWhiteListed = true;
                    break;
                case "innocent":
                    if (gameWorldComponent.isInnocent(player)) isWhiteListed = true;
                    break;
                default:
                    break;
            }
        }

        if (player.getStackInHand(Hand.MAIN_HAND).isEmpty()) {
            List<ItemStack> platter = blockEntity.getStoredItems();
            if (platter.isEmpty()) return ActionResult.SUCCESS;

            // If player already has the item in Holder
            boolean hasPlatterItem = false;

            if (isWhiteListed) {
                for (ItemStack platterItem : platter) {
                    for (int i = 0; i < player.getInventory().size(); i++) {
                        ItemStack invItem = player.getInventory().getStack(i);
                        if (invItem.getItem() == platterItem.getItem() || (invItem.isIn(WatheItemTags.GUNS) && platterItem.isIn(WatheItemTags.GUNS))) {
                            hasPlatterItem = true;
                            player.sendMessage(Text.literal("I already have this item.").formatted(Formatting.GRAY), true);
                            break;
                        }
                    }
                    if (hasPlatterItem) break;
                }
            } else {
                if (!player.isCreative()) {
                    player.sendMessage(Text.literal("What is this? I cannot take this gladly?").formatted(Formatting.GRAY), true);
                }
            }

            if (!hasPlatterItem && (isWhiteListed || player.isCreative())) {
                ItemStack randomItem = platter.get(world.random.nextInt(platter.size()));
                randomItem.setCount(1);
                randomItem.set(DataComponentTypes.MAX_STACK_SIZE, 1);
                player.playSoundToPlayer(SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 1f, 1f);
                player.setStackInHand(Hand.MAIN_HAND, randomItem);
                blockEntity.removeItem(randomItem);
            }
        }

        return ActionResult.PASS;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull World world, BlockState state, BlockEntityType<T> type) {
        if (!world.isClient || !type.equals(WatheBlockEntities.SECURITY_ITEM_HOLDER)) return null;
        return SecurityItemHolderBlockEntity::clientTick;
    }
}
