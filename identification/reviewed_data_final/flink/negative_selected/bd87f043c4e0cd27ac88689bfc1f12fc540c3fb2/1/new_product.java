	public void addTuple(Tuple tuple) {
		if (tuple.getArity() == numOfFields) {
			tupleBatch.add(copyTuple(tuple));
			numOfTuples++;
		} else {
			throw new TupleSizeMismatchException();
		}
	}