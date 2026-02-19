package dev.doctor4t.wathe.block_entity;

import dev.doctor4t.wathe.block.RoundConfirmerBlock;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.index.WatheBlockEntities;
import dev.doctor4t.wathe.index.WatheBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RoundConfirmerBlockEntity extends BlockEntity {

    public RoundConfirmerBlockEntity(BlockPos pos, BlockState state) {
        super(WatheBlockEntities.ROUND_CONFIRMER, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, RoundConfirmerBlockEntity blockEntity){
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(world);
        if (gameWorldComponent.getGameStatus() == GameWorldComponent.GameStatus.ACTIVE) {
            RoundConfirmerBlock.isOn = true;
            world.setBlockState(pos, state.with(RoundConfirmerBlock.ACTIVATED, true));
            world.updateNeighbors(pos, WatheBlocks.ROUND_CONFIRMER);
        } else {
            RoundConfirmerBlock.isOn = false;
            world.setBlockState(pos, state.with(RoundConfirmerBlock.ACTIVATED, false));
            world.updateNeighbors(pos, WatheBlocks.ROUND_CONFIRMER);
        }
    }
}
