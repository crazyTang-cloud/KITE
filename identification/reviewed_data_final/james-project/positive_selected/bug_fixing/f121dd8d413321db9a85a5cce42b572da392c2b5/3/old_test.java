    void insertInitialBrowseStartShouldInsertFirstInstant() {
        testee.insertInitialBrowseStart(OUT_GOING_1, NOW).join();
        testee.insertInitialBrowseStart(OUT_GOING_1, NOW_PLUS_TEN_SECONDS).join();

        assertThat(testee.findBrowseStart(OUT_GOING_1).join())
            .contains(NOW);
    }