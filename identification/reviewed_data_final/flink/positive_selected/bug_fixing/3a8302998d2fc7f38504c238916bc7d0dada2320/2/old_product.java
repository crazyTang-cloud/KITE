	public int[] getGroupingFieldIndexes(final List<String> groupingFields) {
		final int[] fieldIndexes = new int[groupingFields.size()];

		for (int i = 0; i < fieldIndexes.length; ++i) {
			fieldIndexes[i] = this.outputSchema.fieldIndex(groupingFields.get(i));
		}

		return fieldIndexes;
	}