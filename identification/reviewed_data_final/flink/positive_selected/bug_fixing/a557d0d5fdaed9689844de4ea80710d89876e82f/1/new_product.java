	public static <E> void warshall(final BinarySparseMatrix<E> matrix) {
		// Warshall
		for (final E row : matrix.getRows()) {
			final Deque<E> columnsToExplore = new LinkedList<E>(matrix.get(row));
			while (!columnsToExplore.isEmpty()) {
				final E column = columnsToExplore.pop();
				for (final E transitiveNode : matrix.get(column))
					if (!row.equals(transitiveNode) && !matrix.isSet(row, transitiveNode)) {
						matrix.set(row, transitiveNode);
						columnsToExplore.push(transitiveNode);
					}
			}
		}
	}