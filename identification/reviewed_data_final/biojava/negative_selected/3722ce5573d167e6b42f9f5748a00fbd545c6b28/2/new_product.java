	public int getNumIdenticals() {
		if (identicals == -1) {
			identicals = 0;
			for (int i = 1; i <= getLength(); i++) {
				if (getCompoundInQueryAt(i).equalsIgnoreCase(
						getCompoundInTargetAt(i))) {
					identicals++;
				}
			}
			getQuery().clearCache();
			getTarget().clearCache();
		}
		return identicals;
	}