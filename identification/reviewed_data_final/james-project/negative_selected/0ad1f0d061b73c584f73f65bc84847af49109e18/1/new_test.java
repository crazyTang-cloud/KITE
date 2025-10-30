    public void deleteMessagesShouldNotThrowWhenEmptyList() throws Exception {
        testee.delete(ImmutableList.of());
    }