package com.pizzapunch.engine.movement;

import com.pizzapunch.engine.PlayerState;
import com.pizzapunch.engine.Tile;
import java.util.List;

/** Per-tick movement: 1 tile when walking, 2 when running. */
public final class Movement
{
	private Movement()
	{
	}

	public static PlayerState advance(PlayerState player)
	{
		List<Tile> path = player.getPath();
		if (path.isEmpty())
		{
			return player;
		}
		int steps = Math.min(player.isRunning() ? 2 : 1, path.size());
		return player
			.withPosition(path.get(steps - 1))
			.withPath(path.subList(steps, path.size()));
	}
}
