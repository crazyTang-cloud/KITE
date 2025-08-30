    public Flux<Pair<MappingSource, Mapping>> getAllMappings() {
        return executor.executeReactor(retrieveAllMappingsStatement.bind())
            .flatMapMany(Flux::fromIterable)
            .map(row -> Pair.of(
                MappingSource.fromUser(row.getString(USER), row.getString(DOMAIN)),
                Mapping.of(row.getString(MAPPING))));
    }