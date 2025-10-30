    public static <M extends MailboxMessage<Id>, Id extends MailboxId> Comparator<M> comparatorFor(List<String> sort) {
        return sort.stream()
            .map(SortToComparatorConvertor::<M, Id> comparatorForField)
            .reduce(new EmptyComparator<M>(), (x, y) -> x.thenComparing(y));
    }