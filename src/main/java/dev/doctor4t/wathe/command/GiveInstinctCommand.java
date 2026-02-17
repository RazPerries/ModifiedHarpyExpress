package dev.doctor4t.wathe.command;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Collection;

public class GiveInstinctCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("wathe:addInstinct")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(
                                CommandManager.argument("amount", FloatArgumentType.floatArg(-100f, 100f))
                                        .executes(context -> execute(context.getSource(), ImmutableList.of(context.getSource().getEntityOrThrow()), FloatArgumentType.getFloat(context, "amount")))
                                        .then(
                                                CommandManager.argument("targets", EntityArgumentType.entities())
                                                        .executes(context -> execute(context.getSource(), EntityArgumentType.getEntities(context, "targets"), FloatArgumentType.getFloat(context, "amount")))
                                        )
                        )
        );
    }

    private static int execute(ServerCommandSource source, Collection<? extends Entity> targets, float amount) {
        return Wathe.executeSupporterCommand(source,
                () -> {
                    for (Entity target : targets) {
                        PlayerInstinctComponent component = PlayerInstinctComponent.KEY.get(target);
                        component.setInstinctCharge(component.getCharge() + amount);
                    }
                }
        );
    }
}