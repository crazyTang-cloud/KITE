    public List<String> getTokenList() {
        checkTokenized();
        final List<String> list = new ArrayList<String>(tokens.length);
        for (final String element : tokens) {
            list.add(element);
        }
        return list;
    }