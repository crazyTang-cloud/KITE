	public JsonNode readValueAsTree() throws IOException {

		this.state.push(this.root);

		StringBuilder sb = new StringBuilder();
		int nextChar = this.reader.read();

		do {
			char character = (char) nextChar;
			if (insideString && character != '\"') {
				sb.append(character);

			} else {
				this.handler.get(character).handleCharacter(sb, character);
			}
			nextChar = this.reader.read();

		} while ((this.state.top() != root || nextChar != ',')  && (nextChar) != -1);

		if (sb.length() != 0) {
			if(root == state.top())
			root.addValue(JsonParser.parsePrimitive(sb.toString()));
			else return JsonParser.parsePrimitive(sb.toString());
		}

		if(isArray){
			return root.remove(0);
		} else return ((ArrayNode) root.build()).get(0);
		
	}