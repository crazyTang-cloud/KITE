        public static Slice of(Instant sliceStartInstant, Duration sliceWindowSize) {
            return new Slice(sliceStartInstant, sliceWindowSize);
        }