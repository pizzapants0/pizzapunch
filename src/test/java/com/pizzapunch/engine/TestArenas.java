package com.pizzapunch.engine;

import java.util.ArrayList;
import java.util.List;

final class TestArenas
{
	private TestArenas()
	{
	}

	static Arena open(int w, int h)
	{
		return new Arena(w, h, List.of());
	}

	/** 20x20 with a vertical wall at x=10 from y=0..14 (gap at the top). */
	static Arena wall()
	{
		List<Tile> blocked = new ArrayList<>();
		for (int y = 0; y < 15; y++)
		{
			blocked.add(new Tile(10, y));
		}
		return new Arena(20, 20, blocked);
	}
}
