	public static void warshall(final BinarySparseMatrix<Object> matrix) {
		// Warshall
		for (final Object row : matrix.getRows()) {
			final Deque<Object> columnsToExplore = new LinkedList<Object>(matrix.get(row));
			while (!columnsToExplore.isEmpty()) {
				final Object column = columnsToExplore.pop();
				for (final Object transitiveNode : matrix.get(column))
					if (!row.equals(transitiveNode) && !matrix.isSet(row, transitiveNode)) {
						matrix.set(row, transitiveNode);
						columnsToExplore.push(transitiveNode);
					}
			}
		}
	}