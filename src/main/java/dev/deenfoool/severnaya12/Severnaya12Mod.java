package dev.deenfoool.severnaya12;

import dev.deenfoool.severnaya12.command.StationPreview;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Severnaya12Mod implements ModInitializer {
    public static final String MOD_ID = "severnaya12";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("s12")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("info").executes(context -> StationPreview.inspect(context.getSource())))
                        .then(CommandManager.literal("load").executes(context -> StationPreview.load(context.getSource())))
                        .then(CommandManager.literal("clear").executes(context -> StationPreview.clear(context.getSource())))));
        LOGGER.info("Severnaya-12 initialized. In a cheats-enabled world, use /s12 info.");
    }
}
