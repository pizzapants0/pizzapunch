package com.pizzapunch.engine;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.List;
import org.junit.Test;

public class ArenaTest
{
	@Test
	public void walkability()
	{
		Arena a = new Arena(3, 3, List.of(new Tile(1, 1)));
		assertTrue(a.isWalkable(0, 0));
		assertFalse(a.isWalkable(new Tile(1, 1)));
		assertFalse(a.isWalkable(-1, 0));
		assertFalse(a.isWalkable(3, 0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsZeroSize()
	{
		new Arena(0, 5, List.of());
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsBlockedTileOutOfBounds()
	{
		new Arena(3, 3, List.of(new Tile(3, 0)));
	}
}
