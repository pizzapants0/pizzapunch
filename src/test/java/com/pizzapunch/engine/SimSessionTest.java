package com.pizzapunch.engine;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class SimSessionTest
{
	private SimSession newSession()
	{
		return new SimSession(TestArenas.open(30, 30), SimState.initial(99, new Tile(0, 0)));
	}

	private static void walk(SimSession s, int x, int y, int ticks)
	{
		s.queue(new SimInput.Move(new Tile(x, y)), 50);
		for (int i = 0; i < ticks; i++)
		{
			s.tick();
		}
	}

	@Test
	public void loadRestoresStateExactly()
	{
		SimSession s = newSession();
		walk(s, 10, 0, 3);
		byte[] saved = s.getState().toBytes();
		s.save(0);

		walk(s, 0, 20, 8);
		assertFalse(java.util.Arrays.equals(saved, s.getState().toBytes()));

		assertTrue(s.load(0));
		assertArrayEquals(saved, s.getState().toBytes());
	}

	@Test
	public void loadingThenPlayingIsDeterministic()
	{
		SimSession s = newSession();
		walk(s, 10, 10, 2);
		s.save(1);
		walk(s, 25, 3, 6);
		byte[] first = s.getState().toBytes();
		s.load(1);
		walk(s, 25, 3, 6);
		assertArrayEquals(first, s.getState().toBytes());
	}

	@Test
	public void loadDropsPendingInputs()
	{
		SimSession s = newSession();
		s.save(0);
		s.queue(new SimInput.Move(new Tile(5, 5)), 0);
		s.load(0);
		s.tick();
		assertEquals(new Tile(0, 0), s.getState().getPlayer().getPosition());
	}

	@Test
	public void loadEmptySlotFails()
	{
		SimSession s = newSession();
		assertFalse(s.hasSlot(2));
		assertFalse(s.load(2));
		s.save(2);
		assertTrue(s.hasSlot(2));
	}

	@Test(expected = IllegalArgumentException.class)
	public void slotOutOfRangeRejected()
	{
		newSession().save(SimSession.SLOT_COUNT);
	}

	@Test
	public void inputLogRecordsTickAndOffset()
	{
		SimSession s = newSession();
		s.queue(new SimInput.ToggleRun(), 412);
		s.tick();
		assertEquals(1, s.getInputLog().size());
		TimedInput t = s.getInputLog().get(0);
		assertEquals(1, t.getTick());
		assertEquals(412, t.getOffsetMillis());
	}

	@Test
	public void replayStillMatchesAfterBranchingSavestates()
	{
		Arena arena = TestArenas.open(30, 30);
		SimState initial = SimState.initial(5, new Tile(0, 0));
		SimSession s = new SimSession(arena, initial);
		walk(s, 10, 0, 5);
		s.save(0);
		walk(s, 10, 20, 10);
		s.save(1);           // branch A, tick 15
		s.load(0);
		walk(s, 0, 25, 12);  // branch B overwrites ticks 6..17 in the log
		s.load(1);           // back to branch A
		walk(s, 3, 3, 4);

		SimState replayed = Replay.run(arena, initial, s.getInputLog(), s.getState().getTick());
		assertArrayEquals(s.getState().toBytes(), replayed.toBytes());
	}
}
