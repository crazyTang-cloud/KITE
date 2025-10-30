	public void recordFail() throws IOException {
		PactRecord record = new PactRecord(new PactInteger(42));

		record.write(out);
		Assert.assertEquals(42, record.getField(0, PactInteger.class).getValue());

		record.setField(0, new PactInteger(23));
		record.write(out);
		Assert.assertEquals(23, record.getField(0, PactInteger.class).getValue());

		record.clear();
		Assert.assertEquals(0, record.getNumFields());

		PactRecord record2 = new PactRecord(new PactInteger(42));
		record2.read(in);
		Assert.assertEquals(42, record2.getField(0, PactInteger.class).getValue());
		record2.read(in);
		Assert.assertEquals(23, record2.getField(0, PactInteger.class).getValue());
	}