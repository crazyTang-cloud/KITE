	public boolean nextPair(final KeyValuePair<PactLong, PactJsonObject> pair) throws JsonProcessingException,
			IOException {

		if (!this.end) {
			pair.getKey().setValue(this.currentId++);
			pair.getValue().setValue(this.parser.readValueAsTree());
			checkEnd();
			return true;
		}

		return false;
	}