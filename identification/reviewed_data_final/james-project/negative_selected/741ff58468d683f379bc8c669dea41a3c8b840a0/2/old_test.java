    public void testStoreAndRetrieveErrorMapping() throws ErrorMappingException, RecipientRewriteTableException {

        String user = "test";
        String domain = "localhost";
        String error = "bounce!";
        boolean catched = false;

        try {
            assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();

            addMapping(user, domain, error, ERROR_TYPE);
            assertThat(virtualUserTable.getAllMappings()).describedAs("One mappingline").hasSize(1);

            try {
                virtualUserTable.getMappings(user, domain);
            } catch (ErrorMappingException e) {
                catched = true;
            }
            assertThat(catched).describedAs("Error Mapping throw exception").isTrue();

            removeMapping(user, domain, error, ERROR_TYPE);

            assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();
            assertThat(virtualUserTable.getAllMappings()).describedAs("No mapping").isNull();
        } catch (IllegalArgumentException e) {
            fail("Storing failed");
        }

    }