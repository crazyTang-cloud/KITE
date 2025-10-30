	public void replace(final Node toReplace, final Node replacement, final boolean equal) {
		for (final NodePath replaceNode : this.findAll(toReplace, equal)) {
			final int index = replaceNode.getIndex();
			final NodePath incoming = replaceNode.getIncoming();
			this.replaceChild(incoming, index, replacement);
		}
	}