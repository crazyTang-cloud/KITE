        void throttleShouldApplyMaxSize() {
            int windowMaxSize = 3;
            Duration windowDuration = Duration.ofMillis(100);

            Stopwatch stopwatch = Stopwatch.createUnstarted();

            Flux<Integer> originalFlux = Flux.range(0, 10);
            ImmutableList<Long> windowMembership = Throttler.<Integer, Long>forOperation(
                    i -> Mono.fromCallable(() -> stopwatch.elapsed(TimeUnit.MILLISECONDS)))
                .window(windowMaxSize, windowDuration)
                .throttle(originalFlux)
                .doOnSubscribe(signal -> stopwatch.start())
                .map(i -> i / 100)
                .collect(Guavate.toImmutableList())
                .block();

            assertThat(windowMembership)
                .containsExactly(0L, 0L, 0L, 1L, 1L, 1L, 2L, 2L, 2L, 3L);
        }