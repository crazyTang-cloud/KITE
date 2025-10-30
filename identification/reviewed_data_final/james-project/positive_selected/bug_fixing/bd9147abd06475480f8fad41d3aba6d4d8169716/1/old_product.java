        public Flux<U> throttle(Flux<T> flux) {
            return flux.windowTimeout(windowMaxSize, windowDuration)
                .zipWith(Flux.interval(DELAY, windowDuration))
                .flatMap(Tuple2::getT1)
                .flatMap(operation, windowMaxSize);
        }