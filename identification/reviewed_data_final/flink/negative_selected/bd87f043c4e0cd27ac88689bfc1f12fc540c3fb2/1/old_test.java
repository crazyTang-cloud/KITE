	public void exceptionTest() {
		StreamRecord a = new StreamRecord(new Tuple1<String>("Big"));
		try {
			a.setTuple(4, new Tuple1<String>("Data"));
			fail();
		} catch (NoSuchTupleException e) {
		}

		try {
			a.setTuple(new Tuple2<String, String>("Data", "Stratosphere"));
			fail();
		} catch (TupleSizeMismatchException e) {
		}

		StreamRecord b = new StreamRecord();
		try {
			b.addTuple(new Tuple2<String, String>("Data", "Stratosphere"));
			fail();
		} catch (TupleSizeMismatchException e) {
		}

		try {
			a.getField(3);
			fail();
		} catch (NoSuchFieldException e) {
		}
	}