    public static <T> Range<T> between(T element1, T element2, Comparator<T> c) {
        return new Range<T>(element1, element2, c);
    }