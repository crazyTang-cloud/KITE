        void readShouldReturnEmptyWhenAbsent() {
            assertThat(testee().read(URL, KEY_1).join())
                .isEmpty();
        }