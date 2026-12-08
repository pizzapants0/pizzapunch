package com.pizzapunch.engine.movement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.pizzapunch.engine.Arena;
import com.pizzapunch.engine.Tile;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class PathfinderTest
{
	private static Arena open()
	{
		return new Arena(20, 20, List.of());
	}

	@Test
	public void straightLine()
	{
		List<Tile> p = Pathfinder.findPath(open(), new Tile(0, 0), new Tile(3, 0));
		assertEquals(List.of(new Tile(1, 0), new Tile(2, 0), new Tile(3, 0)), p);
	}

	@Test
	public void diagonalFirstThenStraight()
	{
		// OSRS paths go diagonal first, then straight.
		List<Tile> p = Pathfinder.findPath(open(), new Tile(0, 0), new Tile(3, 1));
		assertEquals(3, p.size());
		assertEquals(new Tile(3, 1), p.get(2));
	}

	@Test
	public void sameTileIsEmpty()
	{
		assertTrue(Pathfinder.findPath(open(), new Tile(4, 4), new Tile(4, 4)).isEmpty());
	}

	@Test
	public void noCornerCutting()
	{
		// Block (1,0): a diagonal step from (0,0) to (1,1) must not be taken.
		Arena a = new Arena(5, 5, List.of(new Tile(1, 0)));
		List<Tile> p = Pathfinder.findPath(a, new Tile(0, 0), new Tile(1, 1));
		assertEquals(List.of(new Tile(0, 1), new Tile(1, 1)), p);
	}

	@Test
	public void routesAroundWall()
	{
		List<Tile> blocked = new ArrayList<>();
		for (int y = 0; y < 15; y++)
		{
			blocked.add(new Tile(10, y));
		}
		Arena a = new Arena(20, 20, blocked);
		List<Tile> p = Pathfinder.findPath(a, new Tile(5, 0), new Tile(15, 0));
		assertEquals(new Tile(15, 0), p.get(p.size() - 1));
		for (Tile t : p)
		{
			assertTrue("walked into wall at " + t, a.isWalkable(t));
		}
		assertTrue(p.stream().anyMatch(t -> t.getY() >= 15));
	}

	@Test
	public void unreachableTargetFallsBackToClosestTile()
	{
		// Target (5,5) is fully enclosed.
		List<Tile> blocked = new ArrayList<>();
		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dy = -1; dy <= 1; dy++)
			{
				if (dx != 0 || dy != 0)
				{
					blocked.add(new Tile(5 + dx, 5 + dy));
				}
			}
		}
		Arena a = new Arena(12, 12, blocked);
		List<Tile> p = Pathfinder.findPath(a, new Tile(0, 5), new Tile(5, 5));
		Tile end = p.get(p.size() - 1);
		assertEquals(2, end.distanceTo(new Tile(5, 5)));
		assertEquals(5, end.getY()); // straight-line neighbour beats a corner
	}

	@Test
	public void blockedTargetTileFallsBack()
	{
		Arena a = new Arena(10, 10, List.of(new Tile(5, 5)));
		List<Tile> p = Pathfinder.findPath(a, new Tile(0, 5), new Tile(5, 5));
		assertEquals(new Tile(4, 5), p.get(p.size() - 1));
	}

	@Test
	public void outOfBoundsTargetFallsBackToEdge()
	{
		List<Tile> p = Pathfinder.findPath(open(), new Tile(0, 0), new Tile(25, 0));
		assertEquals(new Tile(19, 0), p.get(p.size() - 1));
	}

	@Test
	public void targetFarOutsideFallbackRadiusGoesNowhere()
	{
		assertTrue(Pathfinder.findPath(open(), new Tile(0, 0), new Tile(100, 100)).isEmpty());
	}

	@Test
	public void outOfBoundsStartGoesNowhere()
	{
		assertTrue(Pathfinder.findPath(open(), new Tile(-1, 0), new Tile(3, 3)).isEmpty());
	}
}
