	public PactRecord jsonToRecord(IJsonNode value, PactRecord target, EvaluationContext context) {
		IArrayNode others;
		if (target == null || target.getNumFields() != 1) {

			// the last element is the field "others"
			target = new PactRecord(this.getHeadSize() + this.getTailSize() + 1);
			others = new ArrayNode();
			target.setField(this.getHeadSize(), SopremoUtil.wrap(others));
		} else {
			// clear the others field if target was already used
			others = (IArrayNode) SopremoUtil.unwrap(target.getField(this.getHeadSize(), JsonNodeWrapper.class));
			others.clear();
		}

		IJsonNode arrayElement;

		// fill the first headSize elements of the arraynode into the record
		for (int i = 0; i < this.getHeadSize(); i++) {
			arrayElement = ((IArrayNode) value).get(i);
			if (!arrayElement.isMissing()) {
				target.setField(i, SopremoUtil.wrap(arrayElement));
			} else { // incoming array is smaller than headSize
				target.setNull(i);
			}
		}

		if (this.getHeadTailSize() < ((IArrayNode) value).size()) {
			// there are still remaining elements in the array we insert them into the others field untill the tail
			// begins
			for (int i = this.getHeadSize(); i < ((IArrayNode) value).size() - this.getTailSize(); i++) {
				others.add(((IArrayNode) value).get(i));
			}
			// fill the rest into tail
			for (int i = ((IArrayNode) value).size() - this.getTailSize(); i < ((IArrayNode) value).size(); i++) {
				arrayElement = ((IArrayNode) value).get(i);
				if (!arrayElement.isMissing()) {
					target.setField(i - others.size() - 1, SopremoUtil.wrap(arrayElement));
				}
				/*
				 * should not happen
				 * else { /
				 * }
				 */
			}

		} else { // tail would possibly not get filled entirely, so we don't need to fill the others field
			for (int i = this.getHeadSize(); i < ((IArrayNode) value).size(); i++) {
				arrayElement = ((IArrayNode) value).get(i);
				if (!arrayElement.isMissing()) {
					target.setField(i + 1, SopremoUtil.wrap(arrayElement));
				} else { // headSize < size(incoming array) < headSize+ tailSize
					target.setNull(i + 1);
				}
			}
		}

		return target;
	}