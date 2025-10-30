	public void replace(Node toReplace, Node replacement, boolean equal) {
		for (NodePath replaceNode : this.findAll(toReplace, equal)) {
			int index = replaceNode.getIndex();
			NodePath incoming = replaceNode.getIncoming();
			this.replaceChild(incoming, index, replacement);
		}
	}