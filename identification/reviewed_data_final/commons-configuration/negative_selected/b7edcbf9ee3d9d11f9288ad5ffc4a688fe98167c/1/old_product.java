        public Builder addChildren(Collection<ImmutableNode> children)
        {
            if (children != null)
            {
                ensureChildrenExist();
                this.children.addAll(children);
            }
            return this;
        }