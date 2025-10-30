	public void testNullNcsMatrix(){
		double[] output = MmtfUtils.getNcsAsArray(null);
		assertArrayEquals(output, new double[0], 0.0);
		Matrix4d[] outputMat = MmtfUtils.getNcsAsMatrix4d(null);
		double[] outputMatArr = MmtfUtils.getNcsAsArray(outputMat);
		assertArrayEquals(outputMatArr, new double[0], 0.0);
	}