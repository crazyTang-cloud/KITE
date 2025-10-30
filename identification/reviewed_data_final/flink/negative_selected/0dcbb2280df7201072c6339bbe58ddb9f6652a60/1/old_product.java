	public static String readString(DataInput in) throws IOException {

		final boolean b = in.readBoolean();

		if(b)
		{
			final int length = in.readInt();
			if(length >= 0)
			{
				final byte[] bytes = new byte[length];
				in.readFully(bytes, 0, length);
				return decode(bytes);
			}
		}
		
		return null;
	}