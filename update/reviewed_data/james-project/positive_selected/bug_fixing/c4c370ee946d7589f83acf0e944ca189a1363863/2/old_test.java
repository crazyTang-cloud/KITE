    public void fromShouldThrowOnEmpty() {
        assertThatThrownBy(() -> CassandraBlobId.from(""))
            .isInstanceOf(IllegalArgumentException.class);
    }