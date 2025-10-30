        void retrieveIndexedFlagsShouldPropagateExceptionWhenNotFound() {
            assertThatThrownBy(() -> testee.retrieveIndexedFlags(mailbox, MESSAGE_UID_4).block())
                .isInstanceOf(IndexNotFoundException.class);
        }