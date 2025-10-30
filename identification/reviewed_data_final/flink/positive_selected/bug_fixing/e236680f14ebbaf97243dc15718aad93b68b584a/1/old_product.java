	public Writer<T> duplicate() {
		return new StringWriter<>(this);
	}