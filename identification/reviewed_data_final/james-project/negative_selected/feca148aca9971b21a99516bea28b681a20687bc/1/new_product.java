    @VisibleForTesting static String sortMappings(String mappings) {
        // check if we need to sort
        // TODO: Maybe we should just return the aliasdomain mapping
        if (mappings != null && mappings.contains(RecipientRewriteTable.ALIASDOMAIN_PREFIX)) {
            Mappings mapCol = MappingsImpl.fromRawString(mappings);
            Iterator<String> mapIt = mapCol.asStrings().iterator();

            List<String> col = new ArrayList<String>(mapCol.size());

            int i = 0;
            while (mapIt.hasNext()) {
                String mapping = mapIt.next();

                if (mapping.startsWith(RecipientRewriteTable.ALIASDOMAIN_PREFIX)) {
                    col.add(i, mapping);
                    i++;
                } else {
                    col.add(mapping);
                }
            }
            return RecipientRewriteTableUtil.CollectionToMapping(col);
        } else {
            return mappings;
        }
    }