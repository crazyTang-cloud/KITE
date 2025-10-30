    public Mono<Void> addMapping(MappingSource source, Mapping mapping) {
        return executor.executeVoidReactor(insertStatement.bind()
            .setString(USER, source.getFixedUser())
            .setString(DOMAIN, source.getFixedDomain())
            .setString(MAPPING, mapping.asString()));
    }