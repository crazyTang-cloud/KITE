	public int compare(byte[] keyBytes1, byte[] keyBytes2, int startKey1, int startKey2, int lenKey1, int lenKey2) {
		try {
			buffer.reset(keyBytes1, startKey1, lenKey1);
			key1 = deserializer.deserialize(key1);

			buffer.reset(keyBytes2, startKey2, lenKey2);
			key2 = deserializer.deserialize(key2);

			return comparator.compare(key1, key2);
		} catch (IOException ioe) {
			throw new RuntimeException(ioe);
		}
	}