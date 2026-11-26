package dev.doctor4t.wathe.item;

import dev.doctor4t.wathe.entity.FirecrackerEntity;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheDataComponentTypes;
import dev.doctor4t.wathe.index.WatheEntities;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;
import net.minecraft.util.Colors;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class FirecrackerItem extends Item implements AdventureUsable {
    public FirecrackerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(@NotNull ItemUsageContext context) {
        if (context.getSide().equals(Direction.UP)) {
            PlayerEntity player = context.getPlayer();
            World world = player.getWorld();
            if (!world.isClient) {
                Hand hand = context.getHand();
                FirecrackerEntity firecracker = WatheEntities.FIRECRACKER.create(world);
                Vec3d spawnPos = context.getHitPos();

                firecracker.setPosition(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ());
                firecracker.setYaw(player.getHeadYaw());
                firecracker.fuseTime = GameConstants.getInTicks(0, player.getStackInHand(hand).getOrDefault(WatheDataComponentTypes.FUSE_TIMER, 15));
                world.spawnEntity(firecracker);
                if (!player.isCreative()) player.getStackInHand(hand).decrement(1);
            }
            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (clickType == ClickType.RIGHT && otherStack.isEmpty())  {
            int fuseTime = stack.getOrDefault(WatheDataComponentTypes.FUSE_TIMER, 15);
            if (fuseTime == 15) stack.set(WatheDataComponentTypes.FUSE_TIMER, 10);
            else if (fuseTime == 10) stack.set(WatheDataComponentTypes.FUSE_TIMER, 5);
            else stack.set(WatheDataComponentTypes.FUSE_TIMER, 15);
            return true;
        } else return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int fuseTime = stack.getOrDefault(WatheDataComponentTypes.FUSE_TIMER, 15);
        tooltip.add(Text.literal("Fuse Time: ").styled(style -> style.withColor(Colors.GRAY))
                .append(Text.literal(fuseTime + "s").styled(style -> style.withColor(Colors.WHITE))));
        super.appendTooltip(stack, context, tooltip, type);
    }
}