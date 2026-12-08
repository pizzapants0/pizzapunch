package com.pizzapunch;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PizzaPunchPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(PizzaPunchPlugin.class);
		RuneLite.main(args);
	}
}
