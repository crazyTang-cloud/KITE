    public static boolean isEqualCollection(final Collection<?> a, final Collection<?> b, final Equator<?> equator) {
        if (equator == null) {
            throw new IllegalArgumentException("equator may not be null");
        }

        if(a.size() != b.size()) {
            return false;
        }

        final Transformer transformer = new Transformer() {
            public EquatorWrapper<?> transform(final Object input) {
                return new EquatorWrapper(equator, input);
            }
        };
        
        return isEqualCollection(collect(a, transformer), collect(b, transformer));
    }