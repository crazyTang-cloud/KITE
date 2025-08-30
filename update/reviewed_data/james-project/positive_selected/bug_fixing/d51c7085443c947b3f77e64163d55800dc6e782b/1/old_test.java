    void getAllMappingsShouldReturnStoredMapping() {
        dao.addMapping(SOURCE, MAPPING).block();

        assertThat(dao.getAllMappings().block()).contains(Pair.of(SOURCE, MappingsImpl.fromMappings(MAPPING)));
    }