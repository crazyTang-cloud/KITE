	public Object getField(int fieldNumber) {
		try {
			return tupleBatch.get(0).getField(fieldNumber);
		} catch (IndexOutOfBoundsException e) {
			throw (new NoSuchFieldException());
		}
	}