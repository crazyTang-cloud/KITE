    public void listToStringShouldReturnSeparatedElementsWhenListContainsMultipleElements() {
        String listToString = StringUtils.listToString(ImmutableList.of("first", "second", "fourth"));
        assertThat(listToString).isEqualTo("[first, second, fourth]");
    }