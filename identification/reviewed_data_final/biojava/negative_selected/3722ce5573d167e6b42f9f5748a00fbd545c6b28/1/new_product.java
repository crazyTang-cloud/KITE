	public int getIndexInTargetForQueryAt(int queryIndex) {
		return getAlignedSequence(2).getSequenceIndexAt(
				getAlignedSequence(1).getAlignmentIndexAt(queryIndex));
	}