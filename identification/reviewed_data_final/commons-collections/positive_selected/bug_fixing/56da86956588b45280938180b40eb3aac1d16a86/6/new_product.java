        public static  <T extends BloomFilter>  Consumer<Deque<T>> noCleanup() {
            return x -> {};
        }