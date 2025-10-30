	public void copyTest() {
		StreamRecord a = new StreamRecord(new Tuple1<String>("Big"));
		StreamRecord b = a.copy();
		assertTrue(a.getField(0).equals(b.getField(0)));
		assertTrue(a.getId().equals(b.getId()));
		b.setId("2");
		b.setTuple(new Tuple1<String>("Data"));
		assertFalse(a.getId().equals(b.getId()));
		assertFalse(a.getField(0).equals(b.getField(0)));
		final int ITERATION = 10000;

		StreamRecord c = new StreamRecord(new Tuple1<String>("Big"));

		long t = System.nanoTime();
		for (int i = 0; i < ITERATION; i++) {
			c.copySerialized();
		}
		long t2 = System.nanoTime() - t;
		System.out.println("Serialized copy:\t" + t2 + " ns");

		t = System.nanoTime();
		for (int i = 0; i < ITERATION; i++) {
			c.copy();
		}
		t2 = System.nanoTime() - t;
		System.out.println("Copy:\t" + t2 + " ns");

	}