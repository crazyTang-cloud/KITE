	public Long getLong(int tupleNumber, int fieldNumber) throws NoSuchTupleException,
			NoSuchFieldException {
		return (Long) getField(tupleNumber, fieldNumber);
	}