	public void setFieldDelimiter(char fieldDelim) {
		if (fieldDelim > Byte.MAX_VALUE) {
			throw new IllegalArgumentException("The field delimiter must be an ASCII character.");
		}
		
		this.fieldDelim = fieldDelim;
	}