    public void testStoreAndRetrieveErrorMapping() throws ErrorMappingException, RecipientRewriteTableException {
        String user = "test";
        String domain = "localhost";
        String error = "bounce!";

        assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();

        addMapping(user, domain, error, ERROR_TYPE);
        assertThat(virtualUserTable.getAllMappings()).describedAs("One mappingline").hasSize(1);

        assertThatThrownBy(() ->
            virtualUserTable.getMappings(user, domain))
            .describedAs("Exception thrown on to many mappings")
            .isInstanceOf(ErrorMappingException.class);

        removeMapping(user, domain, error, ERROR_TYPE);

        assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();
        assertThat(virtualUserTable.getAllMappings()).describedAs("No mapping").isNull();
    }