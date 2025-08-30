	public double getPercentageOfIdentity() {
		double seqid = getNumIdenticals();
		double length = getLength()
				- getAlignedSequence(1).getNumGapPositions()
				- getAlignedSequence(2).getNumGapPositions();
		return seqid / length;
	}