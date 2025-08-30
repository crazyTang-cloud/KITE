    void insertInitialBrowseStartShouldInsertFirstInstant() {
        testee.insertInitialBrowseStart(OUT_GOING_1, NOW).block();
        testee.insertInitialBrowseStart(OUT_GOING_1, NOW_PLUS_TEN_SECONDS).block();

        assertThat(testee.findBrowseStart(OUT_GOING_1).flux().collectList().block())
            .contains(NOW);
    }