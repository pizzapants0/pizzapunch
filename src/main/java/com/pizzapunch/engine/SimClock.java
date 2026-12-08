package com.pizzapunch.engine;

import lombok.Getter;

/**
 * Decides when the simulation advances. Pure logic: the caller supplies the
 * time, so it can be tested without a game client or real timers.
 *
 * <ul>
 *   <li>At 1x speed with a source clock (logged in), the sim ticks on every
 *       source tick, so it inherits the real server tick and its jitter.</li>
 *   <li>At 1x without a source (logged out), it ticks every 600 ms.</li>
 *   <li>Slow-mo ignores the source and ticks every {@code 600 / speed} ms.</li>
 *   <li>While paused, it only ticks when {@link #requestStep()} is called.</li>
 * </ul>
 */
public final class SimClock
{
	public static final long TICK_MS = 600;

	public enum Speed
	{
		QUARTER(0.25),
		HALF(0.5),
		NORMAL(1.0);

		private final double factor;

		Speed(double factor)
		{
			this.factor = factor;
		}

		long periodMs()
		{
			return Math.round(TICK_MS / factor);
		}
	}

	@Getter
	private Speed speed = Speed.NORMAL;
	@Getter
	private boolean paused;
	@Getter
	private boolean sourceAvailable;
	private boolean stepRequested;
	/** Time of the most recent sim tick boundary, or -1 before the first tick. */
	@Getter
	private long lastTickMillis = -1;

	public void setSpeed(Speed speed, long nowMillis)
	{
		this.speed = speed;
		lastTickMillis = nowMillis;
	}

	public void setPaused(boolean paused, long nowMillis)
	{
		this.paused = paused;
		stepRequested = false;
		lastTickMillis = nowMillis;
	}

	/** Whether real game ticks are available to drive the sim. */
	public void setSourceAvailable(boolean available, long nowMillis)
	{
		this.sourceAvailable = available;
		lastTickMillis = nowMillis;
	}

	/** While paused, advance exactly one tick on the next poll. */
	public void requestStep()
	{
		if (paused)
		{
			stepRequested = true;
		}
	}

	/** Call on each real game tick. Returns true if the sim should tick now. */
	public boolean onSourceTick(long nowMillis)
	{
		if (paused || !drivenBySource())
		{
			return false;
		}
		lastTickMillis = nowMillis;
		return true;
	}

	/**
	 * Call frequently from a timer (e.g. every frame). Returns true if the sim
	 * should tick now. Never returns more than one tick per call: falling far
	 * behind skips ticks instead of bursting.
	 */
	public boolean poll(long nowMillis)
	{
		if (paused)
		{
			if (stepRequested)
			{
				stepRequested = false;
				lastTickMillis = nowMillis;
				return true;
			}
			return false;
		}
		if (drivenBySource())
		{
			return false;
		}
		if (lastTickMillis < 0)
		{
			lastTickMillis = nowMillis;
			return false;
		}
		long period = speed.periodMs();
		long elapsed = nowMillis - lastTickMillis;
		if (elapsed < period)
		{
			return false;
		}
		// Keep a steady cadence, but resync if we've fallen more than a tick behind.
		lastTickMillis = elapsed < 2 * period ? lastTickMillis + period : nowMillis;
		return true;
	}

	/** Milliseconds since the last tick boundary, for input timing scores. */
	public long offsetMillis(long nowMillis)
	{
		return lastTickMillis < 0 ? 0 : nowMillis - lastTickMillis;
	}

	private boolean drivenBySource()
	{
		return sourceAvailable && speed == Speed.NORMAL;
	}
}
