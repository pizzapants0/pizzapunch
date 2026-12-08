package com.pizzapunch.engine;

import com.pizzapunch.engine.movement.Movement;
import com.pizzapunch.engine.movement.Pathfinder;
import java.util.List;

/**
 * Deterministic simulation step. Given the same arena, state and inputs,
 * {@link #step} always returns an identical state.
 */
public final class SimEngine
{
	private SimEngine()
	{
	}

	public static SimState step(Arena arena, SimState state, List<SimInput> inputs)
	{
		PlayerState player = state.getPlayer();
		Rng rng = new Rng(state.getRngState());

		// 1. Apply buffered inputs. The last move click in a tick wins.
		SimInput.Move lastMove = null;
		for (SimInput input : inputs)
		{
			if (input instanceof SimInput.ToggleRun)
			{
				player = player.withRunning(!player.isRunning());
			}
			else if (input instanceof SimInput.Move)
			{
				lastMove = (SimInput.Move) input;
			}
		}
		if (lastMove != null)
		{
			player = player.withPath(Pathfinder.findPath(arena, player.getPosition(), lastMove.getTarget()));
		}

		// 2. Movement.
		player = Movement.advance(player);

		return new SimState(state.getTick() + 1, rng.state(), player);
	}
}
