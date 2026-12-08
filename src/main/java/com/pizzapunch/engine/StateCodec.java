package com.pizzapunch.engine;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Hand-written canonical encoding of {@link SimState}. Java serialization is
 * not allowed on the Plugin Hub, and a fixed field order guarantees the same
 * state always produces the same bytes.
 */
final class StateCodec
{
	private static final int VERSION = 1;

	private StateCodec()
	{
	}

	static byte[] encode(SimState s)
	{
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (DataOutputStream out = new DataOutputStream(bytes))
		{
			out.writeByte(VERSION);
			out.writeLong(s.getTick());
			out.writeLong(s.getRngState());
			PlayerState p = s.getPlayer();
			writeTile(out, p.getPosition());
			out.writeBoolean(p.isRunning());
			out.writeInt(p.getPath().size());
			for (Tile t : p.getPath())
			{
				writeTile(out, t);
			}
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
		return bytes.toByteArray();
	}

	private static void writeTile(DataOutputStream out, Tile t) throws IOException
	{
		out.writeInt(t.getX());
		out.writeInt(t.getY());
	}
}
