package com.pizzapunch;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "PizzaPunch",
	description = "Client-side tick and timing practice with savestates and training dummies",
	tags = {"practice", "training", "tick", "timing", "flick"}
)
public class PizzaPunchPlugin extends Plugin
{
	@Override
	protected void startUp()
	{
		log.debug("PizzaPunch started");
	}

	@Override
	protected void shutDown()
	{
		log.debug("PizzaPunch stopped");
	}

	@Provides
	PizzaPunchConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PizzaPunchConfig.class);
	}
}
