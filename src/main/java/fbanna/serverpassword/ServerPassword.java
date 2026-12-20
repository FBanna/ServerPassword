package fbanna.serverpassword;

import fbanna.serverpassword.config.Config;
import fbanna.serverpassword.state.LoginState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;

public class ServerPassword implements ModInitializer {
	public static final String MOD_ID = "serverpassword";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public final static HashMap<UUID, LoginState> WATCHEDPLAYERS = new HashMap<>();


	@Override
	public void onInitialize() {
		Config.init(); // init config


		// Watch leaving players
		ServerConfigurationConnectionEvents.DISCONNECT.register(((listener, server) -> {
			WATCHEDPLAYERS.remove(listener.getOwner().id());
		}));

		// Loading message
		ModContainer container = FabricLoader.getInstance().getModContainer(MOD_ID)
				.orElseThrow(() -> new RuntimeException("Could not get the ServerPassword mod container."));

		LOGGER.info("Initialised ServerPassword version {}!", container.getMetadata().getVersion().getFriendlyString());


	}
}
