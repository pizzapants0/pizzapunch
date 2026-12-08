package com.pizzapunch.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Rebuilds a state from its starting point and input log. Because the engine
 * is deterministic, a replay is just the initial state plus the inputs.
 */
public final class Replay
{
	private Replay()
	{
	}

	/** Steps from {@code initial} up to and including {@code untilTick}. */
	public static SimState run(Arena arena, SimState initial, List<TimedInput> log, long untilTick)
	{
		SimState state = initial;
		int i = 0;
		// Skip anything logged before the starting tick.
		while (i < log.size() && log.get(i).getTick() <= initial.getTick())
		{
			i++;
		}
		while (state.getTick() < untilTick)
		{
			long next = state.getTick() + 1;
			List<SimInput> inputs = new ArrayList<>();
			while (i < log.size() && log.get(i).getTick() == next)
			{
				inputs.add(log.get(i).getInput());
				i++;
			}
			state = SimEngine.step(arena, state, inputs);
		}
		return state;
	}
}
