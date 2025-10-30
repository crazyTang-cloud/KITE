	public void setField(int fieldNumber, Object o) {
		try {
			tupleBatch.get(0).setField(o, fieldNumber);
		} catch (IndexOutOfBoundsException e) {
			throw (new NoSuchFieldException());
		}
	}