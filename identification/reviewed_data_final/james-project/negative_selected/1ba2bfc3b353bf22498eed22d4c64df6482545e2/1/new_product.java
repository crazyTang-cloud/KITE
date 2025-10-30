    public void addAddressMapping(String user, Domain domain, String address) throws RecipientRewriteTableException {
        Mapping mapping = Mapping.address(address)
            .appendDomainFromThrowingSupplierIfNone(this::defaultDomain);

        checkHasValidAddress(mapping);
        checkMapping(user, domain, mapping);

        LOGGER.info("Add address mapping => {} for user: {} domain: {}", mapping, user, domain.name());
        addMapping(user, domain, mapping);
    }