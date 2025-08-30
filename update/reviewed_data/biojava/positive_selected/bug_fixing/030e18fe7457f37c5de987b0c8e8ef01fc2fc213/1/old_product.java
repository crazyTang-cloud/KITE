	public static double[] getNcsAsArray(Matrix4d[] ncsOperators) {
		if(ncsOperators==null){
			return new double[0];
		}
		double[] outList = new double[ncsOperators.length*16];
		for(int i=0; i<ncsOperators.length;i++){
			double[] doubleList = convertToDoubleArray(ncsOperators[i]);
			for(int j=0; j<16; j++){
				outList[i*16+j] = doubleList[j];
			}
		}
		return outList;
	}