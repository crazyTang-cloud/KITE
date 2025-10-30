    public void setFilter(String filter) {
        checkMultiExtension(Filter.class, FILE_KEY, filter);
        this.filter = filter;
    }