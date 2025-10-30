                public int indexOfChild(final ImmutableNode parent,
                        final ImmutableNode child)
                {
                    final List<ImmutableNode> children = super.getChildren(parent);
                    return filterChildrenOfGlobalSection(parent, children)
                            .indexOf(child);
                }