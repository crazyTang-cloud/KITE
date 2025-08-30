        public Builder properties(MessageProperty... properties) {
            this.properties = Optional.of(ImmutableSet.copyOf(properties));
            return this;
        }