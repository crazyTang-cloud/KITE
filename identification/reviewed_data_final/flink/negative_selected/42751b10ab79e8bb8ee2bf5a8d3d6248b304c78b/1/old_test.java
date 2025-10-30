	public void writeReadTest() {
		ByteArrayOutputStream buff = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(buff);

		int num = 42;
		String str = "above clouds";
		StreamRecord rec = new StreamRecord(new Tuple2<Integer, String>(num, str));

		try {
			rec.write(out);
			DataInputStream in = new DataInputStream(new ByteArrayInputStream(buff.toByteArray()));

			StreamRecord newRec = new StreamRecord();
			newRec.read(in);
			@SuppressWarnings("unchecked")
			Tuple2<Integer, String> tupleOut = (Tuple2<Integer, String>) newRec.getTuple(0);

			assertEquals(tupleOut.getField(0), 42);
		} catch (IOException e) {
			fail();
			e.printStackTrace();
		}

	}