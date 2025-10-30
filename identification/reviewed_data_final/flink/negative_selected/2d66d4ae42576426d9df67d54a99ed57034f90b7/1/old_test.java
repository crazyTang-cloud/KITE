	public void testLazy() {
		String javaStr = "haha";
		BinaryString str = BinaryString.fromString(javaStr);
		str.ensureMaterialized();

		// check reference same.
		assertTrue(str.toString() == javaStr);
	}