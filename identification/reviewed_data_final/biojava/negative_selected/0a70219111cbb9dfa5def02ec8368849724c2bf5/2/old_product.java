	public static String getCurrent(String oldPdbId) throws IOException {
		List<String> replacements = getReplacement(oldPdbId,true, false);
		if(replacements != null && !replacements.isEmpty())
			return replacements.get(0);
		else
			return null;
	}