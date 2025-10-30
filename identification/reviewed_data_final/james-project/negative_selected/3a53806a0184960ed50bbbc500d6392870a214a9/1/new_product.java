        public static Stream<Slice> allSlicesTill(Slice firstSlice, Instant endAt) {
            long sliceCount = calculateSliceCount(firstSlice, endAt);
            long startAtSeconds =  firstSlice.getStartSliceInstant().getEpochSecond();
            long sliceWindowSizeInSecond = firstSlice.getSliceWindowSize().getSeconds();

            return LongStream.range(0, sliceCount)
                .map(slicePosition -> startAtSeconds + sliceWindowSizeInSecond * slicePosition)
                .mapToObj(Instant::ofEpochSecond)
                .map(sliceStartInstant -> Slice.of(sliceStartInstant, firstSlice.getSliceWindowSize()));
        }