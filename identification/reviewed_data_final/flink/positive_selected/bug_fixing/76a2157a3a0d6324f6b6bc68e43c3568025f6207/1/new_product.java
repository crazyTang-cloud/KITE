	public boolean nextPair(final KeyValuePair<PactNull, PactJsonObject> pair) throws JsonProcessingException,
			IOException {

		if (!this.end) {
			pair.getValue().setValue(this.parser.readValueAsTree());
			checkEnd();
			return true;
		}

		return false;
	}