    Mono<Map<MappingSource, Mappings>> getAllMappings() {
        return executor.executeReactor(retrieveAllMappingsStatement.bind())
            .map(resultSet -> cassandraUtils.convertToStream(resultSet)
                .map(row -> new UserMapping(MappingSource.fromUser(row.getString(USER), row.getString(DOMAIN)), row.getString(MAPPING)))
                .collect(Guavate.toImmutableMap(
                    UserMapping::getSource,
                    UserMapping::toMapping,
                    Mappings::union)));
    }