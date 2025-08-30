	public static Set<Integer> getPortRangeFromString(String rangeDefinition) throws NumberFormatException {
		Set<Integer> finalSet = new HashSet<>();
		final String[] ranges = rangeDefinition.trim().split(",");
		for(String rawRange: ranges) {
			String range = rawRange.trim();
			int dashIdx = range.indexOf('-');
			if (dashIdx == -1) {
				// only one port in range:
				finalSet.add(Integer.valueOf(range));
			} else {
				// evaluate range
				int start = Integer.valueOf(range.substring(0, dashIdx));
				int end = Integer.valueOf(range.substring(dashIdx+1, range.length()));
				for(int i = start; i <= end; i++) {
					finalSet.add(i);
				}
			}
		}
		return finalSet;
	}