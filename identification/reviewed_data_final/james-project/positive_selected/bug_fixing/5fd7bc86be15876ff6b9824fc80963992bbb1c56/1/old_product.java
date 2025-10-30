        public Builder properties(Property... properties) {
            this.properties = Optional.of(ImmutableList.copyOf(properties));
            return this;
        }