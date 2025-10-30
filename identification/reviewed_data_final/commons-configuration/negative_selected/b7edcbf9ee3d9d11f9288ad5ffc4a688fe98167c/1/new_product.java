        public Builder addChildren(Collection<ImmutableNode> children)
        {
            if (children != null)
            {
                ensureChildrenExist();
                this.children.addAll(filterNull(children));
            }
            return this;
        }