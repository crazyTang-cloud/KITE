    public void testStoreAndRetrieveRegexMapping() throws ErrorMappingException, RecipientRewriteTableException {
        String user = "test";
        String domain = "localhost";
        // String regex = "(.*):{$1}@localhost";
        // String regex2 = "(.+):{$1}@test";
        String regex = "(.*)@localhost";
        String regex2 = "(.+)@test";
        String invalidRegex = ".*):";

        assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();

        addMapping(user, domain, regex, REGEX_TYPE);
        addMapping(user, domain, regex2, REGEX_TYPE);
        assertThat(virtualUserTable.getMappings(user, domain)).describedAs("Two mappings").hasSize(2);
        assertThat(virtualUserTable.getAllMappings()).describedAs("One mappingline").hasSize(1);
        removeMapping(user, domain, regex, REGEX_TYPE);

        assertThatThrownBy(() -> virtualUserTable.addRegexMapping(user, domain, invalidRegex))
            .describedAs("Invalid Mapping throw exception")
            .isInstanceOf(RecipientRewriteTableException.class);


        removeMapping(user, domain, regex2, REGEX_TYPE);


        assertThat(virtualUserTable.getMappings(user, domain)).describedAs("No mapping").isNull();
        assertThat(virtualUserTable.getAllMappings()).describedAs("No mapping").isNull();
    }