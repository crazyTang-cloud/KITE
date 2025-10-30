	public PactRecord jsonToRecord(final IJsonNode value, PactRecord target, final EvaluationContext context) {
		IArrayNode others;
		if (target == null || target.getNumFields() != 1) {

			// the first element is the field "others"
			target = new PactRecord(this.getTailSize() + 1);
			others = new ArrayNode();
			target.setField(0, SopremoUtil.wrap(others));
		} else {
			// clear the others field if target was already used
			others = (IArrayNode) SopremoUtil.unwrap(target.getField(0, JsonNodeWrapper.class));
			others.clear();
		}

		IJsonNode arrayElement;
		final int arraySize = ((IArrayNode) value).size();

		// fill the last tailSize elements of the arraynode into the record
		for (int i = 1; i <= this.getTailSize(); i++) {
			arrayElement = ((IArrayNode) value).get(arraySize - i);
			if (!arrayElement.isMissing())
				target.setField(this.getTailSize() - i + 1, SopremoUtil.wrap(arrayElement));
			else
				target.setNull(this.getTailSize() - i + 1);
		}

		if (this.getTailSize() < arraySize)
			// fill the remaining elements of the array into the leading others field
			for (int i = 0; i < ((IArrayNode) value).size() - this.getTailSize(); i++)
				others.add(((IArrayNode) value).get(i));

		// if (this.getHeadTailSize() < ((IArrayNode) value).size()) {
		// // there are still remaining elements in the array we insert them into the others field
		// for (int i = this.getHeadSize(); i < ((IArrayNode) value).size() - this.getTailSize(); i++) {
		// others.add(((IArrayNode) value).get(i));
		// }
		// // fill the rest into tail
		// for (int i = ((IArrayNode) value).size() - this.getTailSize(); i < ((IArrayNode) value).size(); i++) {
		// arrayElement = ((IArrayNode) value).get(i);
		// if (!arrayElement.isMissing()) {
		// target.setField(i - others.size() - 1, SopremoUtil.wrap(arrayElement));
		// }
		// /*
		// * should not happen
		// * else { /
		// * }
		// */
		// }
		//
		// } else { // tail would possibly not get filled entirely, so we don't need to fill the others field
		// for (int i = this.getHeadSize(); i < ((IArrayNode) value).size(); i++) {
		// arrayElement = ((IArrayNode) value).get(i);
		// if (!arrayElement.isMissing()) {
		// target.setField(i + 1, SopremoUtil.wrap(arrayElement));
		// } else { // headSize < size(incoming array) < headSize+ tailSize
		// target.setNull(i + 1);
		// }
		// }
		// }

		return target;
	}