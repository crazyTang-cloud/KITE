    public void listToStringShouldThrowWhenListIsNull() {
        expectedException.expect(NullPointerException.class);
        StringUtils.listToString(null);
    }