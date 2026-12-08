package com.pizzapunch.engine;

/**
 * Seeded, replayable random number generator (SplitMix64).
 *
 * <p>The full generator state is one {@code long}, stored in {@link SimState},
 * so savestates and replays reproduce every roll exactly.
 */
public final class Rng
{
	private long state;

	public Rng(long state)
	{
		this.state = state;
	}

	public long state()
	{
		return state;
	}

	public long nextLong()
	{
		long z = (state += 0x9E3779B97F4A7C15L);
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Uniform int in [0, bound). */
	public int nextInt(int bound)
	{
		if (bound <= 0)
		{
			throw new IllegalArgumentException("bound must be positive");
		}
		// Rejection sampling avoids modulo bias.
		long limit = Long.MAX_VALUE - (Long.MAX_VALUE % bound);
		long r;
		do
		{
			r = nextLong() >>> 1;
		}
		while (r >= limit);
		return (int) (r % bound);
	}

	/** True with probability p (clamped to [0, 1]). */
	public boolean chance(double p)
	{
		if (p <= 0)
		{
			return false;
		}
		if (p >= 1)
		{
			return true;
		}
		return (nextLong() >>> 11) * 0x1.0p-53 < p;
	}
}
