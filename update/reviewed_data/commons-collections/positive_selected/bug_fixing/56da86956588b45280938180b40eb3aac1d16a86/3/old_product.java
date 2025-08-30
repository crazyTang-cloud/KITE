        public static Consumer<LinkedList<BloomFilter>> removeEmptyTarget() {
            return x -> {
                if (x.getLast().cardinality() == 0) {
                    x.removeLast();
                }
            };
        }