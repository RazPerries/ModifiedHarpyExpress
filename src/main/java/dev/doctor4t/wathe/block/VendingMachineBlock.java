package dev.doctor4t.wathe.block;

import com.mojang.serialization.MapCodec;
import dev.doctor4t.wathe.block_entity.VendingMachineBlockEntity;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class VendingMachineBlock extends BlockWithEntity {
    private static final MapCodec<VendingMachineBlock> CODEC = createCodec(VendingMachineBlock::new);

    public VendingMachineBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(Properties.FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.success(true);
        if (player.getMainHandStack().isEmpty()) {
            if (world.getBlockEntity(pos) instanceof VendingMachineBlockEntity vendingMachineBlockEntity) {
                if (vendingMachineBlockEntity.hasVaultKey) {
                    player.sendMessage(Text.literal("This vending machine contains a vault key."), true);
                } else {
                    player.sendMessage(Text.literal("Someone has already claimed the vault key here."), true);
                }
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient) {
            ArrayList<ItemStack> vendingItems = new ArrayList<>(List.of(WatheItems.NOTE.getDefaultStack()));
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());
            if (world.getBlockEntity(pos) instanceof VendingMachineBlockEntity vendingMachineBlockEntity && stack.isOf(WatheItems.CLUE)) {
                // If Stack is 16 and player is Innocent, give Emergency Revolver
                if (stack.getCount() >= 16 && gameWorldComponent.isInnocent(player)) {
                    player.giveItemStack(WatheItems.EMERGENCY_REVOLVER.getDefaultStack());
                    stack.decrementUnlessCreative(16, player);
                    player.sendMessage(Text.literal("Exchanged clues for revolver!"), true);

                    // If Stack is 12 and player is Innocent, and VaultKey is there, and player is Innocent, give Vault Key
                } else if (stack.getCount() >= 12 && vendingMachineBlockEntity.hasVaultKey /*&& gameWorldComponent.isInnocent(player)*/) {
                    // Add Description to Vault Key
                    ItemStack vaultKey = new ItemStack(WatheItems.VAULT_KEY);
                    if (vendingMachineBlockEntity.vaultKeyName != null) {
                        vaultKey.apply(DataComponentTypes.LORE, LoreComponent.DEFAULT, component -> new LoreComponent(Text.literal(vendingMachineBlockEntity.vaultKeyName).getWithStyle(Style.EMPTY.withItalic(false).withColor(0xFF8C00))));
                    }
                    player.giveItemStack(vaultKey);
                    stack.decrementUnlessCreative(12, player);
                    vendingMachineBlockEntity.setHasVaultKey(false);
                    player.sendMessage(Text.literal("Exchanged clues for vault key!"), true);

                    // Else if Stack is 4+ give random item
                } else if (stack.getCount() >= 4) {
                    stack.decrementUnlessCreative(4, player);
                    Collections.shuffle(vendingItems);
                    player.giveItemStack(vendingItems.getFirst());
                    player.sendMessage(Text.literal("Exchanged clues for random item!"), true);
                }
            }
        }
        return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new VendingMachineBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(Properties.FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return super.getPlacementState(ctx).with(Properties.FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }
}