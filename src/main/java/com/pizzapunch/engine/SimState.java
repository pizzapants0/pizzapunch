package com.pizzapunch.engine;

import lombok.Value;
import lombok.With;

/**
 * Immutable snapshot of the whole simulation. A savestate is just a reference
 * to one of these, so saving and loading can never drift.
 *
 * <p>Later phases add entities, cooldowns, prayers and inventory here.
 */
@Value
@With
public class SimState
{
	long tick;
	long rngState;
	PlayerState player;

	public static SimState initial(long seed, Tile playerStart)
	{
		return new SimState(0, seed, PlayerState.at(playerStart));
	}

	/** Canonical byte encoding, used for determinism checks and replays. */
	public byte[] toBytes()
	{
		return StateCodec.encode(this);
	}
}
