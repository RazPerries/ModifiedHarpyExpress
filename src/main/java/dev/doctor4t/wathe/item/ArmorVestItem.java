package dev.doctor4t.wathe.item;

import dev.doctor4t.wathe.cca.PlayerArmorComponent;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class ArmorVestItem extends Item implements AdventureUsable {
    public ArmorVestItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(@NotNull World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            PlayerArmorComponent playerArmorComponent = PlayerArmorComponent.KEY.get(user);
            if (!playerArmorComponent.hasArmorVest) {
                playerArmorComponent.hasArmorVest = true;
                user.playSoundToPlayer(SoundEvents.ITEM_WOLF_ARMOR_REPAIR, SoundCategory.MASTER, 0.2F, 1F);
                user.sendMessage(Text.literal("You feel more protected as you put on this vest.").withColor(Color.LIGHT_GRAY.getRGB()), true);
                user.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(1, user);
                return TypedActionResult.success(user.getStackInHand(hand));
            } else {
                user.sendMessage(Text.literal("You already have an armored vest on.").withColor(Color.LIGHT_GRAY.getRGB()), true);
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}