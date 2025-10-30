    public static <T> T getLast(List<T> list) {
        return Objects.requireNonNull(list, "list").get(list.size() - 1);
    }