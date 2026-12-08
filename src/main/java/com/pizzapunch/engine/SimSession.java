package com.pizzapunch.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;

/**
 * Mutable driver around the pure engine: buffers inputs, advances ticks,
 * manages savestate slots and records an input log for replays.
 *
 * <p>Not thread-safe. The plugin calls it from a single thread.
 */
public final class SimSession
{
	public static final int SLOT_COUNT = 4;

	@Getter
	private final Arena arena;
	@Getter
	private SimState state;
	private final List<SimInput> pending = new ArrayList<>();
	private final List<Long> pendingOffsets = new ArrayList<>();
	private final List<TimedInput> log = new ArrayList<>();
	private final SimState[] slots = new SimState[SLOT_COUNT];
	/** The input log as it was when each slot was saved. */
	@SuppressWarnings("unchecked")
	private final List<TimedInput>[] slotLogs = new List[SLOT_COUNT];

	public SimSession(Arena arena, SimState initial)
	{
		this.arena = arena;
		this.state = initial;
	}

	/** Buffer an input for the next tick. */
	public void queue(SimInput input, long offsetMillis)
	{
		pending.add(input);
		pendingOffsets.add(offsetMillis);
	}

	/** Advance one tick, applying and logging all buffered inputs. */
	public SimState tick()
	{
		long appliedOn = state.getTick() + 1;
		for (int i = 0; i < pending.size(); i++)
		{
			log.add(new TimedInput(appliedOn, pendingOffsets.get(i), pending.get(i)));
		}
		state = SimEngine.step(arena, state, List.copyOf(pending));
		pending.clear();
		pendingOffsets.clear();
		return state;
	}

	public void save(int slot)
	{
		checkSlot(slot);
		slots[slot] = state;
		slotLogs[slot] = List.copyOf(log);
	}

	/**
	 * Restore a savestate. Buffered inputs are dropped and the input log is
	 * restored to what it was at save time, so a replay from the initial
	 * state always reproduces the current state.
	 *
	 * @return false if the slot is empty
	 */
	public boolean load(int slot)
	{
		checkSlot(slot);
		SimState saved = slots[slot];
		if (saved == null)
		{
			return false;
		}
		state = saved;
		pending.clear();
		pendingOffsets.clear();
		log.clear();
		log.addAll(slotLogs[slot]);
		return true;
	}

	public boolean hasSlot(int slot)
	{
		checkSlot(slot);
		return slots[slot] != null;
	}

	public List<TimedInput> getInputLog()
	{
		return Collections.unmodifiableList(log);
	}

	private static void checkSlot(int slot)
	{
		if (slot < 0 || slot >= SLOT_COUNT)
		{
			throw new IllegalArgumentException("Savestate slot must be 0-" + (SLOT_COUNT - 1) + ": " + slot);
		}
	}
}
