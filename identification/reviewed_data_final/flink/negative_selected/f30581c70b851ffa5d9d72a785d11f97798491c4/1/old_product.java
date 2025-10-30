	public Value getField(int fieldNumber) {
		try {
			return recordBatch.get(0)[fieldNumber];
		} catch (IndexOutOfBoundsException e) {
			throw (new NoSuchFieldException());
		}
	}