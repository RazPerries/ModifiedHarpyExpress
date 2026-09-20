package dev.doctor4t.wathe.block_entity;

import dev.doctor4t.wathe.index.WatheBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class VendingMachineBlockEntity extends BlockEntity {
    public boolean hasVaultKey = true;;
    public String vaultKeyName = "";

    public VendingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(WatheBlockEntities.VENDING_MACHINE, pos, state);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("hasVaultKey", this.hasVaultKey);
        nbt.putString("vaultKeyName", this.vaultKeyName);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        this.setHasVaultKey(nbt.getBoolean("hasVaultKey"));
        this.setVaultKeyName(nbt.getString("vaultKeyName"));
    }

    public void setHasVaultKey(boolean vaultKey) {
        this.hasVaultKey = vaultKey;
    }

    public void setVaultKeyName(String vaultKeyName) {this.vaultKeyName = vaultKeyName;}
}