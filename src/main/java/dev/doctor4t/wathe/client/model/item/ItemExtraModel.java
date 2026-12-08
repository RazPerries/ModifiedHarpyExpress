package dev.doctor4t.wathe.client.model.item;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public class ItemExtraModel {

    public static Identifier UsingItem() {
        return Wathe.id("using");
    }

    public static void registerExtraModel(@NotNull Item item) {
        ModelPredicateProviderRegistry.register(item, UsingItem(), (itemStack, world, entity, seed) -> {
            if (MinecraftClient.getInstance().player == null) return 0.0F;
            if (entity != null) {
                if (entity instanceof PlayerEntity playerEntity) {
                    if (playerEntity.getMainHandStack().isOf(WatheItems.CIGARETTE) && playerEntity.isUsingItem()) {
                        return 1.0F;
                    }
                }
            }
            return 0.0F;
        });
    }
}
