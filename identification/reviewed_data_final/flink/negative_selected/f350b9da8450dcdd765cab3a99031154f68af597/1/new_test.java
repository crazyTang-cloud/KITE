	public void testPopRecord() {
		StreamRecord record1 = (new StreamRecord(1)).setId("1");
		record1.addRecord(new StringValue("V1"));
		faultTolerancyBuffer.addRecord(record1);
		
		assertEquals(record1, faultTolerancyBuffer.popRecord(record1.getId()));
		System.out.println("---------");
	}