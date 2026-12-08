package com.pizzapunch.engine;

import java.util.BitSet;
import java.util.Collection;
import lombok.Getter;

/**
 * Static arena layout. Immutable and shared between states, because it never
 * changes during a run; it is authored scenario data.
 */
public final class Arena
{
	@Getter
	private final int width;
	@Getter
	private final int height;
	private final BitSet blocked;

	public Arena(int width, int height, Collection<Tile> blockedTiles)
	{
		if (width <= 0 || height <= 0)
		{
			throw new IllegalArgumentException("Arena size must be positive: " + width + "x" + height);
		}
		this.width = width;
		this.height = height;
		this.blocked = new BitSet(width * height);
		for (Tile t : blockedTiles)
		{
			if (!inBounds(t.getX(), t.getY()))
			{
				throw new IllegalArgumentException("Blocked tile out of bounds: " + t);
			}
			blocked.set(index(t.getX(), t.getY()));
		}
	}

	public boolean inBounds(int x, int y)
	{
		return x >= 0 && y >= 0 && x < width && y < height;
	}

	public boolean isWalkable(int x, int y)
	{
		return inBounds(x, y) && !blocked.get(index(x, y));
	}

	public boolean isWalkable(Tile t)
	{
		return isWalkable(t.getX(), t.getY());
	}

	private int index(int x, int y)
	{
		return y * width + x;
	}
}
