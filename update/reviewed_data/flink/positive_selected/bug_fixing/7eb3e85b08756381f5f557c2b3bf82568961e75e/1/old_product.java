	public JsonNode readValueAsTree() throws IOException {

		this.state.push(this.root);

		StringBuilder sb = new StringBuilder();
		int nextChar;

		while ((nextChar = this.reader.read()) != -1) {
			char character = (char) nextChar;
			if (insideString && character != '\"') {
				sb.append(character);

			} else {
				this.handler.get(character).handleCharacter(sb, character);
			}

		}

		if (state.top() != root) {
			throw new JsonParseException();
		}

		if (sb.length() != 0) {
			root.addValue(JsonParser.parsePrimitive(sb.toString()));
		}

		return ((ArrayNode) root.build()).get(0);
	}