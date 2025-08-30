        public static Predicate<LayerManager> advanceOnPopulated() {
            return lm -> !lm.filters.peekLast().isEmpty();
        }