package com.pizzapunch.engine;

import java.util.Collections;
import java.util.List;
import lombok.Value;
import lombok.With;

/** Immutable snapshot of the simulated player. */
@Value
@With
public class PlayerState
{
	Tile position;
	boolean running;
	/** Remaining tiles to step through, in order. Empty when standing still. */
	List<Tile> path;

	public PlayerState(Tile position, boolean running, List<Tile> path)
	{
		this.position = position;
		this.running = running;
		this.path = Collections.unmodifiableList(List.copyOf(path));
	}

	public static PlayerState at(Tile position)
	{
		return new PlayerState(position, false, List.of());
	}
}
