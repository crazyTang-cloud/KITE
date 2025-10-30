    public Map<String, Mappings> getAllMappings() throws RecipientRewriteTableException {
        int count = 0;
        Map<String, Mappings> mappings = getAllMappingsInternal();

        if (mappings != null) {
            count = mappings.size();
        }
        LOGGER.debug("Retrieve all mappings. Mapping count: {}", count);
        return mappings;
    }