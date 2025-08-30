	public int parseField(byte[] bytes, int startPos, int limit, char delim, PactDouble field) {
		
		if(this.expNotationEnabled) {
			return parseWithExpNotationEnabled(bytes, startPos, limit, delim, field);
		} else {
			return parseWithExpNotationDisabled(bytes, startPos, limit, delim, field);
		}
		
	}