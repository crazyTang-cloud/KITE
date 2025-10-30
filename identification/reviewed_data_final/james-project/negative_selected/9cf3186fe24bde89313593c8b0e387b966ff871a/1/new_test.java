    public void builderShouldThrowWhenSessionIsNull() {
        assertThatThrownBy(() -> MessageMoveEvent.builder()
                .build())
            .isInstanceOf(NullPointerException.class);
    }