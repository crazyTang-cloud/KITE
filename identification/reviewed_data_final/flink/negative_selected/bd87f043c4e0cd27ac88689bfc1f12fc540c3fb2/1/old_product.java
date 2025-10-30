	public void addTuple(Tuple tuple) {
		if (tuple.getArity() == numOfFields) {
			tupleBatch.add(tuple);
			numOfTuples++;
		} else {
			throw new TupleSizeMismatchException();
		}
	}