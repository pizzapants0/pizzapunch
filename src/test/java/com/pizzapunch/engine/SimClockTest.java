package com.pizzapunch.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class SimClockTest
{
	@Test
	public void loggedInTicksOnSourceOnly()
	{
		SimClock c = new SimClock();
		c.setSourceAvailable(true, 0);
		assertFalse(c.poll(5000));
		assertTrue(c.onSourceTick(600));
		assertTrue(c.onSourceTick(1230)); // jitter is inherited
		assertEquals(1230, c.getLastTickMillis());
	}

	@Test
	public void loggedOutUsesTimer()
	{
		SimClock c = new SimClock();
		assertFalse(c.onSourceTick(0));
		assertFalse(c.poll(0));   // first poll only sets the boundary
		assertFalse(c.poll(599));
		assertTrue(c.poll(600));
		assertFalse(c.poll(1100));
		assertTrue(c.poll(1210)); // keeps cadence: boundary at 1200, not 1210
		assertEquals(1200, c.getLastTickMillis());
	}

	@Test
	public void fallingFarBehindResyncsInsteadOfBursting()
	{
		SimClock c = new SimClock();
		c.poll(0);
		assertTrue(c.poll(5000));
		assertFalse(c.poll(5001));
		assertEquals(5000, c.getLastTickMillis());
	}

	@Test
	public void slowMoIgnoresSourceAndStretchesPeriod()
	{
		SimClock c = new SimClock();
		c.setSourceAvailable(true, 0);
		c.setSpeed(SimClock.Speed.HALF, 0);
		assertFalse(c.onSourceTick(600));
		assertFalse(c.poll(1199));
		assertTrue(c.poll(1200));
		c.setSpeed(SimClock.Speed.QUARTER, 1200);
		assertFalse(c.poll(3599));
		assertTrue(c.poll(3600));
	}

	@Test
	public void pauseAndStep()
	{
		SimClock c = new SimClock();
		c.setSourceAvailable(true, 0);
		c.setPaused(true, 0);
		assertFalse(c.onSourceTick(600));
		assertFalse(c.poll(10_000));
		c.requestStep();
		assertTrue(c.poll(10_001));
		assertFalse(c.poll(10_002)); // exactly one tick per step
		c.setPaused(false, 20_000);
		assertTrue(c.onSourceTick(20_600));
	}

	@Test
	public void stepIgnoredWhenRunning()
	{
		SimClock c = new SimClock();
		c.poll(0);
		c.requestStep();
		assertFalse(c.poll(10));
	}

	@Test
	public void offsetIsTimeSinceBoundary()
	{
		SimClock c = new SimClock();
		assertEquals(0, c.offsetMillis(999));
		c.setSourceAvailable(true, 0);
		c.onSourceTick(600);
		assertEquals(150, c.offsetMillis(750));
	}
}
