	public void testLazy() {
		String javaStr = "haha";
		BinaryString str = BinaryString.fromString(javaStr);
		str.ensureMaterialized();

		// check reference same.
		assertSame(str.toString(), javaStr);
	}