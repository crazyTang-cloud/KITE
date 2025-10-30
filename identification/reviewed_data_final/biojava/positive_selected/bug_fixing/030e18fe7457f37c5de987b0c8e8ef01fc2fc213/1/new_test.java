	public void testNullNcsMatrix(){
		double[][] output = MmtfUtils.getNcsAsArray(null);
		assertNotNull(output);
		Matrix4d[] outputMat = MmtfUtils.getNcsAsMatrix4d(null);
		assertNotNull(outputMat);
		double[][] outputMatArr = MmtfUtils.getNcsAsArray(outputMat);
		assertNotNull(outputMatArr);
	}