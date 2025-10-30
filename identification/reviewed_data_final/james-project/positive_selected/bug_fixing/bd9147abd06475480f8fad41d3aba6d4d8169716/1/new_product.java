    public static <T, U> RequiresQuantity<T, U> throttle() {
        return elements -> duration -> operation -> {
            Preconditions.checkArgument(elements > 0, "'windowMaxSize' must be strictly positive");
            Preconditions.checkArgument(!duration.isNegative(), "'windowDuration' must be strictly positive");
            Preconditions.checkArgument(!duration.isZero(), "'windowDuration' must be strictly positive");

            return flux -> flux
                .windowTimeout(elements, duration)
                .zipWith(Flux.interval(DELAY, duration))
                .flatMap(Tuple2::getT1, elements, elements)
                .flatMap(operation, elements);
        };
    }