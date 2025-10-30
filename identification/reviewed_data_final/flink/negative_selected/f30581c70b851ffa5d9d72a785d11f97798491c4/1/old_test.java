	public void exceptionTest() {
		StreamRecord a = new StreamRecord(new StringValue("Big"));
		try {
			a.setRecord(4, new StringValue("Data"));
			fail();
		} catch (NoSuchRecordException e) {
		}

		try {
			a.setRecord(new StringValue("Data"), new StringValue("Stratosphere"));
			fail();
		} catch (RecordSizeMismatchException e) {
		}

		StreamRecord b = new StreamRecord();
		try {
			b.addRecord(new StringValue("Data"), new StringValue("Stratosphere"));
			fail();
		} catch (RecordSizeMismatchException e) {
		}
		
		try {
			a.getField(3);
			fail();
		} catch (NoSuchFieldException e) {
		}
	}