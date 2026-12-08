package dev.doctor4t.wathe.datagen;

import dev.doctor4t.ratatouille.util.TextUtils;
import dev.doctor4t.wathe.index.WatheBlocks;
import dev.doctor4t.wathe.index.WatheEntities;
import dev.doctor4t.wathe.index.WatheItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class WatheLangGen extends FabricLanguageProvider {

    public WatheLangGen(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup wrapperLookup, @NotNull TranslationBuilder builder) {
        WatheBlocks.registrar.generateLang(wrapperLookup, builder);
        WatheItems.registrar.generateLang(wrapperLookup, builder);
        WatheEntities.registrar.generateLang(wrapperLookup, builder);

//        builder.add(WatheItems.LETTER.getTranslationKey() + ".instructions", "Instructions");
//        builder.add("tip.letter.killer.tooltip1", "Thank you for taking this job. Please eliminate the following targets:");
//        builder.add("tip.letter.killer.tooltip.target", "- %s");
//        builder.add("tip.letter.killer.tooltip2", "Please do so with the utmost discretion and do not get caught. Good luck.");
//        builder.add("tip.letter.killer.tooltip3", "");
//        builder.add("tip.letter.killer.tooltip4", "P.S.: Don't forget to use your instinct [Left Alt] and use the train's exterior to relocate.");
//
//        builder.add(WatheItems.LETTER.getTranslationKey() + ".notes", "Notes");
//        builder.add("tip.letter.detective.tooltip1", "Multiple homicides, several wealthy victims.");
//        builder.add("tip.letter.detective.tooltip2", "Have to be linked... Serial killer? Assassin? Killer?");
//        builder.add("tip.letter.detective.tooltip3", "Potential next victims frequent travelers of the Harpy Express.");
//        builder.add("tip.letter.detective.tooltip4", "Perfect situation to corner but need to keep targets safe.");

        builder.add("lobby.players.count", "Players boarded: %s / %s");
        builder.add("lobby.autostart.active", "Game will start once 6+ players are boarded");
        builder.add("lobby.autostart.time", "Game starting in %ss");
        builder.add("lobby.autostart.starting", "Game starting");

        builder.add("announcement.role.civilian", "Civilian!");
        builder.add("announcement.role.vigilante", "Vigilante!");
        builder.add("announcement.role.killer", "Killer!");
        builder.add("announcement.role.loose_end", "Loose End!");
        builder.add("announcement.title.civilian", "Civilians");
        builder.add("announcement.title.vigilante", "Vigilantes");
        builder.add("announcement.title.killer", "Killers");
        builder.add("announcement.title.loose_end", "Loose Ends");

        builder.add("announcement.welcome", "Welcome aboard %s");
        builder.add("announcement.premise", "There is a killer aboard the train.");
        builder.add("announcement.premises", "There are %s killers aboard the train.");
        builder.add("announcement.goal.civilian", "Stay safe and survive till the end of the ride.");
        builder.add("announcement.goal.vigilante", "Eliminate any murderers and protect the civilians.");
        builder.add("announcement.goal.killer", "Eliminate a passenger to succeed, before time runs out.");
        builder.add("announcement.goals.civilian", "Stay safe and survive till the end of the ride.");
        builder.add("announcement.goals.vigilante", "Eliminate any murderers and protect the civilians.");
        builder.add("announcement.goals.killer", "Eliminate all civilians before time runs out.");
        builder.add("announcement.win.civilian", "Passengers Win!");
        builder.add("announcement.win.vigilante", "Passengers Win!");
        builder.add("announcement.win.killer", "Killers Win!");
        builder.add("announcement.win.loose_end", "%s Wins!");
        builder.add("announcement.loose_ends.welcome", "Welcome aboard... Loose End.");
        builder.add("announcement.loose_ends.premise", "Everybody on the train has a derringer and a knife.");
        builder.add("announcement.loose_ends.goal", "Tie all loose ends before they tie you. Good luck.");
        builder.add("announcement.loose_ends.winner", "%s Wins!");

        builder.add("tip.letter.name", "Dear %s, welcome aboard the Harpy Express!");
        builder.add("tip.letter.room", "Please find attached your ticket as well as the key for accessing");
        builder.add("tip.letter.room.grand_suite", "the Grand Suite");
        builder.add("tip.letter.room.cabin_suite", "your Cabin Suite");
        builder.add("tip.letter.room.twin_cabin", "your Twin Cabin");
        builder.add("tip.letter.tooltip1", "%s for your trip on the 1st of January 1923.");
        builder.add("tip.letter.tooltip2", "La Sirène wishes you a pleasant and safe voyage.");
        builder.add("tip.skin", "Skin: ");
        builder.add("tip.change_skin", " [Right-click to change (supporter only)]");

        builder.add("itemGroup.wathe.building", "Wathe: Building Blocks");
        builder.add("itemGroup.wathe.decoration", "Wathe: Decoration & Functional");
        builder.add("itemGroup.wathe.equipment", "Wathe: Equipment");

        builder.add("container.cargo_box", "Cargo Box");
        builder.add("container.cabinet", "Cabinet");
        builder.add("subtitles.block.cargo_box.close", "Cargo Box closes");
        builder.add("subtitles.block.cargo_box.open", "Cargo Box opens");
        builder.add("subtitles.block.door.toggle", "Door operates");
        builder.add("subtitles.item.crowbar.pry", "Crowbar pries door");

        builder.add("tip.door.locked", "This door is locked and cannot be opened.");
        builder.add("tip.door.requires_key", "This door is locked and requires a key to be opened.");
        builder.add("tip.door.requires_different_key", "This door is locked and requires a different key to be opened.");
        builder.add("tip.door.jammed", "This door is jammed and cannot be opened at the moment!");
        builder.add("tip.derringer.used", "Used: cannot be shot anymore, get a kill for another chance!");

        builder.add("tip.cooldown", "On cooldown: %s");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.KNIFE) + ".tooltip", "Hold + Release to stab a player. Can always attack to knock players back (no cooldown)\nHold down until you see the knife stop pulling back or wait ~1.2s (adjust for latency) before releasing\nKnifes have a unique equip and use animation. When held down and on kill, they also make noise\nAfter a kill, cannot be used for 50s\n50s CD | Unlimited | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.CEREMONIAL_DAGGER) + ".tooltip", "Hold + Release to stab a player. Can always attack to knock players back (no cooldown)\nKnife Variant: Has shorter cooldown (30s)\n30s CD | Unlimited | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.KNIFE) + ".tooltip", "Hold + Release to stab a player.\nKnife Variant: Single-use Knife. Cannot knockback\nShanks are usually temporary given or are conditional\n50s CD | Single-Use | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.REVOLVER) + ".tooltip", "Point + Use at a player to shoot them (up to 16 blocks away)\nShooting an innocent as an innocent will cause you to die of guilt\nKillers cannot obtain the standard revolver, but can get other revolvers that will look like this revolver\n10s CD | Unlimited | Visible");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.EMERGENCY_REVOLVER) + ".tooltip", "Point + Use at a player to shoot them (up to 16 blocks away)\nRevolver Variant: Single-Use Revolver. Looks identical to the standard revolver\nShooting an innocent as an innocent will cause you to die of guilt\nObtainable through Killer Shop and Innocent Clue Exchange\n10s CD | Single-Use | Visible");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.DERRINGER) + ".tooltip", "Point + Use at a player to shoot them (up to 8 blocks away)\nRevolver Variant: Has one bullet that replenishes after any kill. Halved range of standard revolver\nOnly available in Derringer Psycho Mode or Loose Ends Gamemode\n1s CD | Unlimited | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.GRENADE) + ".tooltip", "Use to throw, explodes on impact\nHas roughly a 3x3 block radius. Is not your friend\nNo CD | Single-Use | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.PSYCHO_MODE) + ".tooltip", "\"Do you like hurting people?\"\nUpon purchase, hides your identity and gives you a bat for 30 seconds\nYour stamina drain is halved and you gain one instance of temporary armor during psycho duration\nBat kills on full swings. You are forced to equip the bat throughout the duration of the ability\n2min CD | Unlimited | Ability (Lasts 30s)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.GUN_PSYCHO_MODE) + ".tooltip", "\"Do you like shooting people?\"\nUpon purchase, hides your identity and gives you a derringer for 30 seconds. Additionally refreshes knife cooldowns\nYour stamina and instinct drain is halved during psycho duration. You are not given armor\nDerringer kills can replenish a bullet. You are allowed to use other items during this ability\n2min CD | Unlimited | Ability (Lasts 30s)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.BAT) + ".tooltip", "Attack with a full swing at a player to kill them\nYou are forced to hold out this weapon during psycho mode\n1s Windup | Unlimited | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.POISON_VIAL) + ".tooltip", "Use on food/drink trays to poison it\nNo CD | Single-Use | Concealed");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.FIRECRACKER) + ".tooltip", "Use on a ground surface. Starts a 15-5s fuse\nRight-click the firecracker in inventory to change fuse time.\nAvailable fuse times: 15s - 10s - 5s\nGood to simulate gunshots and lure people\nNo CD | Single-Use | Visible");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.SCORPION) + ".tooltip", "Use on a bed to poison it\nWhoever sleeps in that bed will be stung. Including you\nNo CD | Single-Use | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.LOCKPICK) + ".tooltip", "Use on any locked door to open it. Has limited uses\nSneak + Use on a door to jam it for 40 seconds (Breaks the lockpick)\nNo CD | 10 Durability | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.CROWBAR) + ".tooltip", "Use on any door to breach it open permanently\nBreached doors cannot be fixed except for the Technician's wrench\n10s CD | Unlimited | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.BODY_BAG) + ".tooltip", "Use on a dead player to remove it\n1m20s CD | Single-Use | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.BLACKOUT) + ".tooltip", "Turn off all lights aboard for 15 to 20 seconds\nUse your instinct [left-alt] to see your targets in the dark\nActivated instantly on purchase, 2 minute cooldown");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.NOTE) + ".tooltip", "Write a message and pin it for others to see\nSneak + Use to write a message, then Use on a wall or floor to place\nNo CD | Consumable | Concealed");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.TRASH_ITEM) + ".tooltip", "Hold out an item and buy this to delete it from your inventory\nWARNING: There are no fail-safes if you delete the wrong item\nBe absolutely sure to hold out the right item before buying!\nBlacklisted Deletions: Key, Bat, Revolver, Master Key");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.VAULT_KEY) + ".tooltip", "Use on a vault door to open it. One time use!\nOnce used, the vault door will remain open for the rest of the match\nNo CD | Single-Use | Visible (Innocent Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.CLUE) + ".tooltip", "Currency for Vending Machines. Using 4 clues will give you a random civilian item\nFor Innocents: using 12 clues will give you a vault key if it hasn't been taken\nUsing 16 clues will instead give you an emergency revolver\nFor Evils: A stack of 8 clues can be redeemed for 75 coins (shift + right-click to redeem)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.MALICE_BOOSTER) + ".tooltip", "Drink to regain 60% instinct and cure Poison\nHas an unusual drinking sound. Don't drink near civilians!\nNo CD | Consumable | Visible (Evil Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.ARMOR_VEST) + ".tooltip", "Use to apply a layer of protect to yourself\nProtects against one instance of bullet/knife attack\nNo CD | Single-Use | Visible (Vault Item)");
        builder.add(TextUtils.getItemTranslationKey(WatheItems.CIGARETTE) + ".tooltip", "A smoking item for the smoking task\nRequired to be adjacent to an ash tray or be outside to use\nHold use for 3s to puff out a smoke\n2s CD | 2 Uses | Visible (Task Item)");

        builder.add("game.win.killers", "The killers reached their kill count, they win!");
        builder.add("game.win.passengers", "All killers were eliminated: the passengers win!");
        builder.add("game.win.time", "The killers ran out of time: the passengers win!");
        builder.add("game.win.loose_end", "They tied all of their loose ends!");

        builder.add("key.wathe.instinct", "Instinct");
        builder.add("category.wathe.keybinds", "Wathe");

        builder.add("task.feel", "You feel like ");
        builder.add("task.fake", "You could fake ");
        builder.add("task.sleep", "getting some sleep.");
        builder.add("task.outside", "getting some fresh air.");
        builder.add("task.sit", "sitting down somewhere.");
        builder.add("task.binge", "binging on food and drinks.");
        builder.add("task.smoke", "having a smoke break.");
        builder.add("task.drink", "getting a drink.");
        builder.add("task.eat", "getting a snack.");
        builder.add("game.player.stung", "You feel something stinging you in your sleep.");
        builder.add("game.psycho_mode.time", "Psycho Mode: %s");
        builder.add("game.psycho_mode.text", "Kill them all!");
        builder.add("game.psycho_mode.over", "Psycho Mode Over!");
        builder.add("game.tip.cohort", "Killer Cohort");
        builder.add("game.start_error.not_enough_players", "Game cannot start: %s players minimum are required.");
        builder.add("game.start_error.game_running", "Game cannot start: a game is already running. Please try again from the lobby.");

        builder.add("wathe.gui.reset", "Clear");

        builder.add("wathe.map_variables.help", """
                    gameModeAndMapEffect: The default game mode and map effect the map will use (with auto-start or when using the train horn).
                    spawnPos: The spawn position and orientation players will be reset to once the game ends.
                    spectatorSpawnPos: The spawn position and orientation players will be set to when set as spectators at the start of a game.
                    readyArea: The lobby area which players need to be in to be selected for a game.
                    playAreaOffset: The offset players will be teleported by from the ready area into the play area.
                    playArea: The play area outside which players will be eliminated.
                    resetTemplateArea: The template that will be copied over the play area in order to reset the map.
                    resetPasteOffset: The offset at which the template should be pasted.
                """);
        builder.add("wathe.map_variables.set", "Map variable %s successfully set to %s");

        builder.add("wathe.game_settings.help", """
                    weights: The role weight system that keeps track of the roles players got and favorizes players who did not get vigilante / killer yet to get those roles. Disable if you wish for full-random.
                    autoStart: Time before the game starts automatically when enough players are boarded in seconds.
                    backfire: When a civilian shoots an innocent, chance said civilian will shoot themselves instead. 0 (default) is 0%, 1 is 100%.
                    roleDividend: The amount of players for which 1 of the role will be chosen (default: 5 for both roles). E.g: 4 -> 1 in 4 players will be that role, meaning 2 of that role for 8 people, 3 for 12, etc...
                    bounds: Enable or disable game bounds that limit spectators to the play area.
                """);

        builder.add("commands.supporter_only", "Super silly supporter commands are reserved for Patreon and YouTube members; if you wanna try them out, please consider supporting! <3");

        builder.add("wathe.midnightconfig.title", "The Last Voyage of the Harpy Express - Config");
        builder.add("wathe.midnightconfig.ultraPerfMode", "Ultra Performance Mode");
        builder.add("wathe.midnightconfig.ultraPerfMode.tooltip", "Disables scenery for a worse visual experience but maximum performance. Lowers render distance to 2.");
        builder.add("wathe.midnightconfig.disableScreenShake", "Disable Screen Shake");

        builder.add("wathe.argument.game_mode.invalid", "Game mode could not be found");
        builder.add("wathe.argument.map_effect.invalid", "Map effect could not be found");
    }
}
