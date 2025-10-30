    public Mapping appendDomain(Domain domain) {
        Preconditions.checkNotNull(domain);
        return new MappingImpl("", mapping + "@" + domain.asString());
    }