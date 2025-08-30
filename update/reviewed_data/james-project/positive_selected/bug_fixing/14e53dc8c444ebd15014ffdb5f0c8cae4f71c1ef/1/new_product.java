        public Keywords fromSet(Set<Keyword> setKeywords) {
            validator.orElse(keywords -> {})
                .validate(setKeywords);

            return new Keywords(setKeywords.stream()
                    .filter(filter.orElse(keyword -> true))
                    .collect(Guavate.toImmutableSet()));
        }