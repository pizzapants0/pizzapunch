package com.pizzapunch.engine;

import lombok.Value;

/** A tile coordinate in the simulated arena. (0,0) is the south-west corner. */
@Value
public class Tile
{
	int x;
	int y;

	public Tile translate(int dx, int dy)
	{
		return new Tile(x + dx, y + dy);
	}

	/** Chebyshev distance, which is how OSRS measures tile distance. */
	public int distanceTo(Tile other)
	{
		return Math.max(Math.abs(x - other.x), Math.abs(y - other.y));
	}
}
