	public void testFailBeforeNotify() throws Exception {
		context.harness.open();
		context.harness.processElement("42", 0);
		context.harness.snapshot(0, 1);
		context.harness.processElement("43", 2);
		OperatorStateHandles snapshot = context.harness.snapshot(1, 3);

		assertTrue(context.tmpDirectory.setWritable(false));
		try {
			context.harness.processElement("44", 4);
			context.harness.snapshot(2, 5);
			fail("something should fail");
		}
		catch (Exception ex) {
			if (!(ex.getCause() instanceof FileNotFoundException)) {
				throw ex;
			}
			// ignore
		}
		context.close();

		assertTrue(context.tmpDirectory.setWritable(true));

		context.open();
		context.harness.initializeState(snapshot);

		assertExactlyOnceForDirectory(context.targetDirectory, Arrays.asList("42", "43"));
		context.close();

		assertEquals(0, context.tmpDirectory.listFiles().length);
	}