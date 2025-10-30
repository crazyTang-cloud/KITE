	public void testAddRecord() {
		StreamRecord record = (new StreamRecord(1)).setId("1");
		record.addRecord(new StringValue("V1"));
		faultTolerancyBuffer.addRecord(record);
		assertEquals((Integer) 3,
				faultTolerancyBuffer.getAckCounter().get(record.getId()));
		assertArrayEquals(record.getRecord(0), faultTolerancyBuffer
				.getRecordBuffer().get(record.getId()).getRecord(0));
	}