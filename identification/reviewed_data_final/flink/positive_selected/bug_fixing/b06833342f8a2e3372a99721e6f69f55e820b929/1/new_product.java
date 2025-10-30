		public Iterator<JsonNode> iterator() {
			RecordToJsonIterator iterator = new RecordToJsonIterator(schema);
			iterator.setIterator(this.pairs.iterator());
			return iterator;
		}