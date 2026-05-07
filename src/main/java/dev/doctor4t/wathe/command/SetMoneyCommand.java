package dev.doctor4t.wathe.command;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Collection;

public class SetMoneyCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("wathe:setMoney")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(context -> set(ImmutableList.of(context.getSource().getEntityOrThrow()), IntegerArgumentType.getInteger(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> set(EntityArgumentType.getEntities(context, "targets"), IntegerArgumentType.getInteger(context, "amount")))
                                        )
                                )
                        )
                        .then(CommandManager.literal("add")
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(context -> add(ImmutableList.of(context.getSource().getEntityOrThrow()), IntegerArgumentType.getInteger(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> add(EntityArgumentType.getEntities(context, "targets"), IntegerArgumentType.getInteger(context, "amount")))
                                        )
                                )
                        )
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(context -> remove(ImmutableList.of(context.getSource().getEntityOrThrow()), IntegerArgumentType.getInteger(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> remove(EntityArgumentType.getEntities(context, "targets"), IntegerArgumentType.getInteger(context, "amount")))
                                        )
                                )
                        )
        );
    }

    private static int set(Collection<? extends Entity> targets, int amount) {
        for (Entity target : targets) {
            PlayerShopComponent.KEY.get(target).setBalance(amount);
        }
        return 1;
    }

    private static int add(Collection<? extends Entity> targets, int amount) {
        for (Entity target : targets) {
            PlayerShopComponent.KEY.get(target).setBalance(PlayerShopComponent.KEY.get(target).balance + amount);
        }
        return 1;
    }

    private static int remove(Collection<? extends Entity> targets, int amount) {
        for (Entity target : targets) {
            if (PlayerShopComponent.KEY.get(target).balance < amount) {
                PlayerShopComponent.KEY.get(target).setBalance(0);
            } else {
                PlayerShopComponent.KEY.get(target).setBalance(PlayerShopComponent.KEY.get(target).balance - amount);
            }
        }
        return 1;
    }
}