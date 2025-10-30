	public String getString(int tupleNumber, int fieldNumber) throws NoSuchTupleException,
			NoSuchFieldException {
		return (String) getField(tupleNumber, fieldNumber);
	}