    void retrieveSourcesShouldReturnStoredMappingSource() {
        dao.addMapping(MAPPING, SOURCE).block();

        assertThat(dao.retrieveSources(MAPPING).collectList().block()).containsOnly(SOURCE);
    }