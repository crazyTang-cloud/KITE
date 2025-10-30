	public NodePath getPath(Node startNode, int... indizes) {
		int startIndex = -1;
		for (int index = 0; index < this.startNodes.size(); index++)
			if (this.startNodes.get(index) == startNode) {
				startIndex = index;
				break;
			}

		if (startIndex == -1)
			throw new IllegalArgumentException("unknown start node");

		NodePath nodePath = new NodePath(this.root, startNode, startIndex);
		for (int pathIndex : indizes)
			nodePath = nodePath.followConnection(pathIndex);
		return nodePath;
	}