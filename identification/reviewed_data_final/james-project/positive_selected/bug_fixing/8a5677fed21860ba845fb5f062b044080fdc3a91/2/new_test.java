    void allSlicesTillShouldReturnSameSlicesWhenEndAtsAreInTheSameInterval() {
        Stream<Slice> allSlicesEndAtTheStartOfWindow = Slice.allSlicesTill(FIRST_SLICE, FIRST_SLICE_INSTANT_NEXT_TWO_HOUR, ONE_HOUR_SLICE_WINDOW);
        Stream<Slice> allSlicesEndAtTheMiddleOfWindow = Slice.allSlicesTill(FIRST_SLICE, FIRST_SLICE_INSTANT_NEXT_TWO_HOUR.plusSeconds(1000), ONE_HOUR_SLICE_WINDOW);
        Stream<Slice> allSlicesEndAtTheEndWindow = Slice.allSlicesTill(FIRST_SLICE, FIRST_SLICE_INSTANT_NEXT_TWO_HOUR.plusSeconds(ONE_HOUR_IN_SECONDS - 1), ONE_HOUR_SLICE_WINDOW);

        Slice [] allSlicesInThreeHours = {
            FIRST_SLICE,
            Slice.of(FIRST_SLICE_INSTANT_NEXT_HOUR),
            Slice.of(FIRST_SLICE_INSTANT_NEXT_TWO_HOUR)};

        assertThat(allSlicesEndAtTheStartOfWindow)
            .containsExactly(allSlicesInThreeHours);

        assertThat(allSlicesEndAtTheMiddleOfWindow)
            .containsExactly(allSlicesInThreeHours);

        assertThat(allSlicesEndAtTheEndWindow)
            .containsExactly(allSlicesInThreeHours);
    }