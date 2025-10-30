    public ImmutableNode removeAttribute(final String name)
    {
        final Map<String, Object> newAttrs = new HashMap<>(attributes);
        if (newAttrs.remove(name) != null)
        {
            return createWithNewAttributes(newAttrs);
        }
        return this;
    }