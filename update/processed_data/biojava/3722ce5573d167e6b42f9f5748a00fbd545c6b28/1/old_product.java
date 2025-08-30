	public double getPercentageOfIdentity() {
		double seqid = getNumIdenticals();
		return seqid / getLength();
	}