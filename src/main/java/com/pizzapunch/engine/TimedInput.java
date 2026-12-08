package com.pizzapunch.engine;

import lombok.Value;

/**
 * An input together with when it happened. The timing doesn't affect the
 * simulation; it's kept for scoring and the input timeline.
 */
@Value
public class TimedInput
{
	/** The sim tick the input was applied on. */
	long tick;
	/** Milliseconds after the previous tick boundary that the input arrived. */
	long offsetMillis;
	SimInput input;
}
