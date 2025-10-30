    public ImmutableNode replaceChild(final ImmutableNode oldChild,
            final ImmutableNode newChild)
    {
        checkChildNode(newChild);
        final Builder builder = new Builder(children.size(), attributes);
        boolean foundChild = false;
        for (final ImmutableNode c : children)
        {
            if (c == oldChild)
            {
                builder.addChild(newChild);
                foundChild = true;
            }
            else
            {
                builder.addChild(c);
            }
        }

        return foundChild ? createWithBasicProperties(builder) : this;
    }