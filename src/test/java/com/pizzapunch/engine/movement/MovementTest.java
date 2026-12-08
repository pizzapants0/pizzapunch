package com.pizzapunch.engine.movement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.pizzapunch.engine.PlayerState;
import com.pizzapunch.engine.Tile;
import java.util.List;
import org.junit.Test;

public class MovementTest
{
	private static final List<Tile> PATH = List.of(new Tile(1, 0), new Tile(2, 0), new Tile(3, 0));

	@Test
	public void walkingMovesOneTile()
	{
		PlayerState p = Movement.advance(new PlayerState(new Tile(0, 0), false, PATH));
		assertEquals(new Tile(1, 0), p.getPosition());
		assertEquals(2, p.getPath().size());
	}

	@Test
	public void runningMovesTwoTiles()
	{
		PlayerState p = Movement.advance(new PlayerState(new Tile(0, 0), true, PATH));
		assertEquals(new Tile(2, 0), p.getPosition());
		p = Movement.advance(p);
		assertEquals(new Tile(3, 0), p.getPosition()); // only one tile left
		assertTrue(p.getPath().isEmpty());
	}

	@Test
	public void standingStillIsNoop()
	{
		PlayerState p = PlayerState.at(new Tile(4, 4));
		assertEquals(p, Movement.advance(p));
	}
}
