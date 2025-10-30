	public int getNumSimilars() {
		if (similars == -1) {
			similars = 0;
			for (int i = 1; i <= getLength(); i++) {

				C c1 = getCompoundInQueryAt(i);
				C c2 = getCompoundInTargetAt(i);

				if (c1 instanceof AminoAcidCompound
						&& c2 instanceof AminoAcidCompound) {
					short value = matrix.getValue((AminoAcidCompound) c1,
							(AminoAcidCompound) c2);
					if (value > 0)
						similars++;
				} else {

					if (getCompoundSet().compoundsEquivalent(c1, c2)) {
						similars++;
					}
				}
			}
			getQuery().clearCache();
			getTarget().clearCache();
		}
		return similars;
	}