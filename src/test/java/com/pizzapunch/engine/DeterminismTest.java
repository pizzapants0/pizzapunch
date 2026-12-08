package com.pizzapunch.engine;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.Test;

public class DeterminismTest
{
	private static List<List<SimInput>> randomInputs(long seed, int ticks)
	{
		Random r = new Random(seed);
		List<List<SimInput>> all = new ArrayList<>();
		for (int t = 0; t < ticks; t++)
		{
			List<SimInput> tick = new ArrayList<>();
			int n = r.nextInt(3);
			for (int i = 0; i < n; i++)
			{
				tick.add(r.nextInt(5) == 0
					? new SimInput.ToggleRun()
					: new SimInput.Move(new Tile(r.nextInt(20), r.nextInt(20))));
			}
			all.add(tick);
		}
		return all;
	}

	private static List<byte[]> run(Arena arena, long seed, List<List<SimInput>> inputs)
	{
		SimState s = SimState.initial(seed, new Tile(2, 2));
		List<byte[]> out = new ArrayList<>();
		for (List<SimInput> tick : inputs)
		{
			s = SimEngine.step(arena, s, tick);
			out.add(s.toBytes());
		}
		return out;
	}

	@Test
	public void sameSeedAndInputsGiveByteIdenticalStates()
	{
		Arena arena = TestArenas.wall();
		for (long seed = 0; seed < 20; seed++)
		{
			List<List<SimInput>> inputs = randomInputs(seed, 300);
			List<byte[]> a = run(arena, seed, inputs);
			List<byte[]> b = run(arena, seed, inputs);
			assertEquals(a.size(), b.size());
			for (int i = 0; i < a.size(); i++)
			{
				assertArrayEquals("seed " + seed + " tick " + i, a.get(i), b.get(i));
			}
		}
	}

	@Test
	public void replayFromLogReproducesSessionState()
	{
		Arena arena = TestArenas.wall();
		SimState initial = SimState.initial(42, new Tile(2, 2));
		SimSession session = new SimSession(arena, initial);
		List<List<SimInput>> inputs = randomInputs(7, 200);
		for (List<SimInput> tick : inputs)
		{
			for (SimInput in : tick)
			{
				session.queue(in, 123);
			}
			session.tick();
		}
		SimState replayed = Replay.run(arena, initial, session.getInputLog(), session.getState().getTick());
		assertArrayEquals(session.getState().toBytes(), replayed.toBytes());
	}

	@Test
	public void tickCounterAdvancesByOne()
	{
		SimState s = SimState.initial(1, new Tile(0, 0));
		s = SimEngine.step(TestArenas.open(5, 5), s, List.of());
		assertEquals(1, s.getTick());
	}
}
