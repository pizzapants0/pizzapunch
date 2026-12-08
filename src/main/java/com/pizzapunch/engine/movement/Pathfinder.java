package com.pizzapunch.engine.movement;

import com.pizzapunch.engine.Arena;
import com.pizzapunch.engine.Tile;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Breadth-first pathfinding modelled on the OSRS client: fixed neighbour order
 * (W, E, S, N, SW, SE, NW, NE), diagonals only when both adjacent orthogonal
 * tiles are free, and a fallback to the closest reachable tile when the target
 * can't be reached. This is an approximation for size-1 movers.
 */
public final class Pathfinder
{
	/** Radius around an unreachable target searched for a fallback tile. */
	static final int FALLBACK_RADIUS = 10;

	private static final int[][] DIRECTIONS = {
		{-1, 0}, {1, 0}, {0, -1}, {0, 1},
		{-1, -1}, {1, -1}, {-1, 1}, {1, 1},
	};

	private Pathfinder()
	{
	}

	/**
	 * Returns the tiles to step through from {@code start} (exclusive) toward
	 * {@code target}. Empty if already there or nothing better is reachable.
	 */
	public static List<Tile> findPath(Arena arena, Tile start, Tile target)
	{
		int w = arena.getWidth();
		int h = arena.getHeight();
		if (!arena.inBounds(start.getX(), start.getY()))
		{
			return List.of();
		}

		int[] dist = new int[w * h];
		int[] parent = new int[w * h];
		java.util.Arrays.fill(dist, -1);

		int startIdx = start.getY() * w + start.getX();
		dist[startIdx] = 0;
		parent[startIdx] = -1;
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add(startIdx);

		while (!queue.isEmpty())
		{
			int idx = queue.poll();
			int x = idx % w;
			int y = idx / w;
			if (x == target.getX() && y == target.getY())
			{
				break;
			}
			for (int[] d : DIRECTIONS)
			{
				int nx = x + d[0];
				int ny = y + d[1];
				if (!canStep(arena, x, y, d[0], d[1]))
				{
					continue;
				}
				int nIdx = ny * w + nx;
				if (dist[nIdx] != -1)
				{
					continue;
				}
				dist[nIdx] = dist[idx] + 1;
				parent[nIdx] = idx;
				queue.add(nIdx);
			}
		}

		int endIdx = chooseEnd(arena, dist, target);
		if (endIdx == -1 || endIdx == startIdx)
		{
			return List.of();
		}

		List<Tile> path = new ArrayList<>();
		for (int i = endIdx; i != startIdx; i = parent[i])
		{
			path.add(new Tile(i % w, i / w));
		}
		Collections.reverse(path);
		return path;
	}

	private static boolean canStep(Arena arena, int x, int y, int dx, int dy)
	{
		if (!arena.isWalkable(x + dx, y + dy))
		{
			return false;
		}
		if (dx != 0 && dy != 0)
		{
			return arena.isWalkable(x + dx, y) && arena.isWalkable(x, y + dy);
		}
		return true;
	}

	/**
	 * The target if reachable; otherwise the reachable tile within
	 * {@link #FALLBACK_RADIUS} closest to it (squared Euclidean distance,
	 * then shortest path, then scan order).
	 */
	private static int chooseEnd(Arena arena, int[] dist, Tile target)
	{
		int w = arena.getWidth();
		int tx = target.getX();
		int ty = target.getY();
		if (arena.inBounds(tx, ty) && dist[ty * w + tx] != -1)
		{
			return ty * w + tx;
		}

		int best = -1;
		int bestScore = Integer.MAX_VALUE;
		int bestDist = Integer.MAX_VALUE;
		for (int x = tx - FALLBACK_RADIUS; x <= tx + FALLBACK_RADIUS; x++)
		{
			for (int y = ty - FALLBACK_RADIUS; y <= ty + FALLBACK_RADIUS; y++)
			{
				if (!arena.inBounds(x, y))
				{
					continue;
				}
				int idx = y * w + x;
				if (dist[idx] == -1)
				{
					continue;
				}
				int dx = x - tx;
				int dy = y - ty;
				int score = dx * dx + dy * dy;
				if (score < bestScore || (score == bestScore && dist[idx] < bestDist))
				{
					best = idx;
					bestScore = score;
					bestDist = dist[idx];
				}
			}
		}
		return best;
	}
}
