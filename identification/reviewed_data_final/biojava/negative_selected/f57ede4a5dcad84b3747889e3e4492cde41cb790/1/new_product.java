	public int getNumGaps() {
		if (numGaps == -1) {
			numGaps = 0;
			numGapPositions = 0;
			C cGap = getCompoundSet().getCompoundForString(gap);
			boolean inGap = false;
			for (C compound : getAsList()) {
				if (compound == null || compound.equalsIgnoreCase(cGap)) {
					if (!inGap) {
						numGaps++;
						inGap = true;
					}
					numGapPositions++;
				} else {
					inGap = false;
				}
			}
		}
		return numGaps;
	}