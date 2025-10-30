    public Mono<Void> addMapping(Mapping mapping, MappingSource source) {
        return executor.executeVoidReactor(insertStatement.bind()
            .setString(MAPPING_TYPE, mapping.getType().asPrefix())
            .setString(MAPPING_VALUE, mapping.getMappingValue())
            .setString(SOURCE, source.asMailAddressString()));
    }