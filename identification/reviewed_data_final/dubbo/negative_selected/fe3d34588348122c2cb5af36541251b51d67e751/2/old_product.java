    public void setFilter(String filter) {
        checkMultiExtension(Filter.class, Constants.FILE_KEY, filter);
        this.filter = filter;
    }