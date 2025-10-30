    public static <T> T getFirst(List<T> list) {
        return Objects.requireNonNull(list, "list").get(0);
    }