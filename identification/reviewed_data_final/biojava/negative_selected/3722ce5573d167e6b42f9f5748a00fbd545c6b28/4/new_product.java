	public int getIndexInQueryForTargetAt(int targetIndex) {
		return getAlignedSequence(1).getSequenceIndexAt(
				getAlignedSequence(2).getAlignmentIndexAt(targetIndex));
	}