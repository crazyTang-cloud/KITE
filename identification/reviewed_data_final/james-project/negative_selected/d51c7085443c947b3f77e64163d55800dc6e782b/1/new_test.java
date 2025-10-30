    void retrieveMappingsShouldReturnStoredMapping() {
        dao.addMapping(SOURCE, MAPPING).block();

        assertThat(dao.retrieveMappings(SOURCE).blockOptional()).contains(MappingsImpl.fromMappings(MAPPING));
    }