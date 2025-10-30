    public static <T> Predicate<T> exceptionPredicate() {
        return ExceptionPredicate.<T>exceptionPredicate();
    }