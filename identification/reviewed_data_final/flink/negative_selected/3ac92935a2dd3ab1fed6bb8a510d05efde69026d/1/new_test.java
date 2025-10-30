	public void getFieldSpeedTest() {

		final int ITERATION = 10000;

		StreamRecord record = new StreamRecord(new Tuple4<Integer, Long, String, String>(0, 42L,
				"Stratosphere", "Streaming"));

		long t = System.nanoTime();
		for (int i = 0; i < ITERATION; i++) {
			record.getField(0, 3);
		}
		long t2 = System.nanoTime() - t;
		System.out.println("getField:\t" + t2 + " ns");

		t = System.nanoTime();
		for (int i = 0; i < ITERATION; i++) {
			record.getFieldFast(0, 3);
		}
		t2 = System.nanoTime() - t;
		System.out.println("getFieldFast:\t" + t2 + " ns");

	}