package com.pizzapunch.engine;

import lombok.Value;

/**
 * A player input to the simulation. Inputs are buffered and applied at the
 * start of the next sim tick, as OSRS does.
 */
public interface SimInput
{
	/** Click a tile to walk or run there. The last move input in a tick wins. */
	@Value
	class Move implements SimInput
	{
		Tile target;
	}

	/** Toggle the run orb. */
	@Value
	class ToggleRun implements SimInput
	{
	}
}
