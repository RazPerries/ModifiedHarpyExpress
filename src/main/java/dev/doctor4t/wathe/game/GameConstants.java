package dev.doctor4t.wathe.game;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.ShopEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public interface GameConstants {
    // Logistics
    int FADE_TIME = 40;
    int FADE_PAUSE = 20;

    // Blocks
    int DOOR_AUTOCLOSE_TIME = getInTicks(0, 5);

    // Items
    Map<Item, Integer> ITEM_COOLDOWNS = new HashMap<>();

    static void init() {
        ITEM_COOLDOWNS.put(WatheItems.KNIFE, getInTicks(0, 50));
        ITEM_COOLDOWNS.put(WatheItems.REVOLVER, getInTicks(0, 10));
        ITEM_COOLDOWNS.put(WatheItems.DERRINGER, getInTicks(0, 1));
        ITEM_COOLDOWNS.put(WatheItems.EMERGENCY_REVOLVER, getInTicks(0, 10));
        ITEM_COOLDOWNS.put(WatheItems.GRENADE, getInTicks(0, 0));
        ITEM_COOLDOWNS.put(WatheItems.LOCKPICK, getInTicks(0, 0));
        ITEM_COOLDOWNS.put(WatheItems.CROWBAR, getInTicks(0, 10));
        ITEM_COOLDOWNS.put(WatheItems.BODY_BAG, getInTicks(1, 20));
        ITEM_COOLDOWNS.put(WatheItems.PSYCHO_MODE, getInTicks(2, 0));
        ITEM_COOLDOWNS.put(WatheItems.GUN_PSYCHO_MODE, getInTicks(2, 0));
        ITEM_COOLDOWNS.put(WatheItems.BLACKOUT, getInTicks(2, 0));
        ITEM_COOLDOWNS.put(WatheItems.CEREMONIAL_DAGGER, getInTicks(0, 30));
        ITEM_COOLDOWNS.put(WatheItems.SHANK, getInTicks(0, 50));
        ITEM_COOLDOWNS.put(WatheItems.CIGARETTE, getInTicks(0, 2));
    }

    int JAMMED_DOOR_TIME = getInTicks(0, 40);

    // Corpses
    int TIME_TO_DECOMPOSITION = getInTicks(1, 0);
    int DECOMPOSING_TIME = getInTicks(4, 0);

    // Task Variables
    float MOOD_GAIN = 0.5f;
    float MOOD_DRAIN = 1f / getInTicks(4, 0);
    int TIME_TO_FIRST_TASK = getInTicks(0, 30);
    int MIN_TASK_COOLDOWN = getInTicks(0, 30);
    int MAX_TASK_COOLDOWN = getInTicks(1, 0);
    int SLEEP_TASK_DURATION = getInTicks(0, 12);
    int OUTSIDE_TASK_DURATION = getInTicks(0, 12);
    int SITTING_TASK_DURATION = getInTicks(0, 8);
    int SMOKE_COUNT = 2;
    int BINGE_EAT_COUNT = 2;
    int BINGE_DRINK_COUNT = 2;
    float MID_MOOD_THRESHOLD = 0.55f;
    float DEPRESSIVE_MOOD_THRESHOLD = 0.2f;
    float ITEM_PSYCHOSIS_CHANCE = .5f; // in percent
    int ITEM_PSYCHOSIS_REROLL_TIME = 200;
    // Shop Variables
    List<ShopEntry> SHOP_ENTRIES = Util.make(new ArrayList<>(), entries -> {
        entries.add(new ShopEntry(WatheItems.KNIFE.getDefaultStack(), 50, ShopEntry.Type.WEAPON));
        entries.add(new ShopEntry(WatheItems.CEREMONIAL_DAGGER.getDefaultStack(), 150, ShopEntry.Type.WEAPON));
        entries.add(new ShopEntry(WatheItems.EMERGENCY_REVOLVER.getDefaultStack(), 300, ShopEntry.Type.WEAPON));
        entries.add(new ShopEntry(WatheItems.GRENADE.getDefaultStack(), 300, ShopEntry.Type.WEAPON));
        entries.add(new ShopEntry(WatheItems.PSYCHO_MODE.getDefaultStack(), 300, ShopEntry.Type.WEAPON) {
            @Override
            public boolean onBuy(@NotNull PlayerEntity player) {
                return PlayerShopComponent.usePsychoMode(player);
            }
        });
        entries.add(new ShopEntry(WatheItems.GUN_PSYCHO_MODE.getDefaultStack(), 400, ShopEntry.Type.WEAPON) {
            @Override
            public boolean onBuy(@NotNull PlayerEntity player) {
                return PlayerShopComponent.useGunPsychoMode(player);
            }
        });
        entries.add(new ShopEntry(WatheItems.POISON_VIAL.getDefaultStack(), 60, ShopEntry.Type.POISON));
        entries.add(new ShopEntry(WatheItems.SCORPION.getDefaultStack(), 40, ShopEntry.Type.POISON));
        entries.add(new ShopEntry(WatheItems.FIRECRACKER.getDefaultStack(), 10, ShopEntry.Type.TOOL));
        entries.add(new ShopEntry(WatheItems.LOCKPICK.getDefaultStack(), 75, ShopEntry.Type.TOOL));
        entries.add(new ShopEntry(WatheItems.CROWBAR.getDefaultStack(), 25, ShopEntry.Type.TOOL));
        entries.add(new ShopEntry(WatheItems.BODY_BAG.getDefaultStack(), 90, ShopEntry.Type.TOOL));
        entries.add(new ShopEntry(WatheItems.BLACKOUT.getDefaultStack(), 200, ShopEntry.Type.TOOL) {
            @Override
            public boolean onBuy(@NotNull PlayerEntity player) {
                return PlayerShopComponent.useBlackout(player);
            }
        });
        entries.add(new ShopEntry(new ItemStack(WatheItems.NOTE, 4), 10, ShopEntry.Type.TOOL));
        entries.add(new ShopEntry(new ItemStack(WatheItems.MALICE_BOOSTER, 1), 60, ShopEntry.Type.TOOL));
        entries.addLast(new ShopEntry(WatheItems.TRASH_ITEM.getDefaultStack(), 0, ShopEntry.Type.TOOL) {
            @Override
            public boolean onBuy(@NotNull PlayerEntity player) {
                return PlayerShopComponent.useTrash(player);
            }
        });
    });
    int MONEY_START = 100;
    Function<Long, Integer> PASSIVE_MONEY_TICKER = time -> {
        if (time % getInTicks(0, 10) == 0) {
            return 5;
        }
        return 0;
    };
    int MONEY_PER_KILL = 100;
    int MONEY_PER_DEATH = 25;
    int PSYCHO_MODE_ARMOUR = 1;

    // Outside Penalty Timers
    int OUTSIDE_PENALTY_MINOR = getInTicks(1, 0);
    int OUTSIDE_PENALTY_MAJOR = getInTicks(2, 0);
    int OUTSIDE_PENALTY_MAXIMUM = getInTicks(2, 30);

    // Timers
    int PSYCHO_TIMER = getInTicks(0, 30);
    int FIRECRACKER_TIMER = getInTicks(0, 15);
    int BLACKOUT_MIN_DURATION = getInTicks(0, 15);
    int BLACKOUT_MAX_DURATION = getInTicks(0, 20);
    int TIME_ON_CIVILIAN_KILL = getInTicks(0, 50);
    int TIME_ON_CIVILIAN_DEATH = getInTicks(0, 25);

    static int getInTicks(int minutes, int seconds) {
        return (minutes * 60 + seconds) * 20;
    }

    interface DeathReasons {
        Identifier GENERIC = Wathe.id("generic");
        Identifier KNIFE = Wathe.id("knife_stab");
        Identifier GUN = Wathe.id("gun_shot");
        Identifier BAT = Wathe.id("bat_hit");
        Identifier GRENADE = Wathe.id("grenade");
        Identifier POISON = Wathe.id("poison");
        Identifier FELL_OUT_OF_TRAIN = Wathe.id("fell_out_of_train");
        Identifier GUILT = Wathe.id("guilt");
    }
}