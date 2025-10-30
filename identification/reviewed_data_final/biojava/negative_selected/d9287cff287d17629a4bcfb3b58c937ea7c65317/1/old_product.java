	public static List<ResidueRange> parseMultiple(String string, AtomPositionMap map) {
		String[] parts = string.split(",");
		List<ResidueRange> list = new ArrayList<ResidueRange>(parts.length);
		for (String part : parts) {
			list.add(parse(part, map));
		}
		return list;
	}