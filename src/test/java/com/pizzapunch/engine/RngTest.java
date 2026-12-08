package com.pizzapunch.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RngTest
{
	@Test
	public void sameSeedSameSequence()
	{
		Rng a = new Rng(123);
		Rng b = new Rng(123);
		for (int i = 0; i < 1000; i++)
		{
			assertEquals(a.nextLong(), b.nextLong());
		}
		assertEquals(a.state(), b.state());
	}

	@Test
	public void resumingFromStateContinuesSequence()
	{
		Rng a = new Rng(5);
		a.nextLong();
		Rng b = new Rng(a.state());
		assertEquals(a.nextLong(), b.nextLong());
	}

	@Test
	public void nextIntInRangeAndCoversValues()
	{
		Rng r = new Rng(1);
		boolean[] seen = new boolean[6];
		for (int i = 0; i < 10_000; i++)
		{
			int v = r.nextInt(6);
			assertTrue(v >= 0 && v < 6);
			seen[v] = true;
		}
		for (boolean s : seen)
		{
			assertTrue(s);
		}
	}

	@Test(expected = IllegalArgumentException.class)
	public void nextIntRejectsNonPositive()
	{
		new Rng(1).nextInt(0);
	}

	@Test
	public void chanceEdgesAndRoughRate()
	{
		Rng r = new Rng(2);
		assertFalse(r.chance(0));
		assertTrue(r.chance(1));
		int hits = 0;
		for (int i = 0; i < 100_000; i++)
		{
			if (r.chance(0.25))
			{
				hits++;
			}
		}
		assertTrue("hits=" + hits, hits > 24_000 && hits < 26_000);
	}
}
