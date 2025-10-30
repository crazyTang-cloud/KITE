                public ImmutableNode getChild(final ImmutableNode node, final int index)
                {
                    final List<ImmutableNode> children = super.getChildren(node);
                    return filterChildrenOfGlobalSection(node, children).get(
                            index);
                }