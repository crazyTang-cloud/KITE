	public void copyTest() {
		// TODO:test ID copy
		StreamRecord a = new StreamRecord(new Tuple1<String>("Big"));
		StreamRecord b = a.copy();
		assertTrue(a.getField(0).equals(b.getField(0)));
		assertTrue(a.getId().equals(b.getId()));
		b.setId("2");
		b.setTuple(new Tuple1<String>("Data"));
		assertFalse(a.getId().equals(b.getId()));
		assertFalse(a.getField(0).equals(b.getField(0)));

		StreamRecord c = new StreamRecord(new Tuple1<String>("Big"));

		long t = System.nanoTime();
		c.copySerialized();
		System.out.println("Serialized copy:\t" + (System.nanoTime() - t));

		t = System.nanoTime();
		c.copy();
		System.out.println("New copy:\t" + (System.nanoTime() - t));

	}