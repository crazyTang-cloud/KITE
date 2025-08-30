        void readShouldReturnEmptyWhenAbsent() {
            assertThat(testee().read(URL, KEY_1).block())
                .isEmpty();
        }