package bleedinginheaven;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class BleedingInHeaven implements ModInitializer {
	public static final String MOD_ID = "bleedinginheaven";
	/** The only player allowed to use /lockplayer. */
	public static final String OWNER_IGN = "bleedinginheaven";
	/** Safety ceiling for the seconds argument (1 hour). */
	public static final int MAX_SECONDS = 3600;

	public static boolean isOwner(ServerPlayer player) {
		return player != null && player.getGameProfile().name().equalsIgnoreCase(OWNER_IGN);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(LockPayload.ID, LockPayload.CODEC);

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(Commands.literal("lockplayer")
				.requires(src -> isOwner(src.getPlayer()))
				.then(Commands.argument("player", EntityArgument.player())
					.then(Commands.argument("seconds", IntegerArgumentType.integer(1, MAX_SECONDS))
						.executes(ctx -> {
							ServerPlayer sender = ctx.getSource().getPlayer();
							if (!isOwner(sender)) {
								ctx.getSource().sendFailure(Component.literal("You cannot use this command."));
								return 0;
							}
							ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
							int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
							String targetName = target.getGameProfile().name();

							if (!ServerPlayNetworking.canSend(target, LockPayload.ID)) {
								ctx.getSource().sendFailure(Component.literal(
									targetName + " does not have the Bleedinginheaven mod installed."));
								return 0;
							}

							ServerPlayNetworking.send(target, new LockPayload(seconds));
							ctx.getSource().sendSuccess(() -> Component.literal(
								"Froze " + targetName + " for " + seconds + " seconds."), false);
							return 1;
						})))));
	}
}
