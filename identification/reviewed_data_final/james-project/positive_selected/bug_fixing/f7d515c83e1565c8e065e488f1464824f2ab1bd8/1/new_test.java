    public void testAliasDomainMapping() throws ErrorMappingException, RecipientRewriteTableException {
        String domain = "realdomain";
        Domain aliasDomain = Domain.of("aliasdomain");
        String user = "user";
        String user2 = "user2";

        assertThat(virtualUserTable.getAllMappings()).describedAs("No mappings").isEmpty();

        addMapping(RecipientRewriteTable.WILDCARD, aliasDomain, user2 + "@" + domain, Type.Address);
        addMapping(RecipientRewriteTable.WILDCARD, aliasDomain, domain, Type.Domain);

        assertThat(virtualUserTable.getMappings(user, aliasDomain))
            .describedAs("Domain mapped as first, Address mapped as second")
            .isEqualTo(MappingsImpl.builder()
                .add(MappingImpl.address(user + "@" + domain))
                .add(MappingImpl.address(user2 + "@" + domain))
                .build());

        removeMapping(RecipientRewriteTable.WILDCARD, aliasDomain, user2 + "@" + domain, Type.Address);

        removeMapping(RecipientRewriteTable.WILDCARD, aliasDomain, domain, Type.Domain);
    }