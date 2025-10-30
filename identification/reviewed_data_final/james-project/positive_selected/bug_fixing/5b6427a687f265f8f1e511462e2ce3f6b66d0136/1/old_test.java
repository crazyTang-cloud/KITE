    public void indexMessageShouldThrowWhenJsonIsNull() {
        assertThatThrownBy(() -> testee.index("1", null))
            .isInstanceOf(IllegalArgumentException.class);
    }