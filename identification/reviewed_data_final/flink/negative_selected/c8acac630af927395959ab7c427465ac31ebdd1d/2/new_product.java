		public void aggregate(final JsonNode node, final EvaluationContext context) {
			this.value += ((DoubleNode) node).getDoubleValue();
			this.count++;
		}