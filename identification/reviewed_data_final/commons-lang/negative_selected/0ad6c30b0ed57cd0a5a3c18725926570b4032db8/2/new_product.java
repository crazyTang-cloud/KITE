    public boolean contains(T element) {
        if (element == null) {
            return false;
        }
        return (comparator.compare(element, minimum) > -1) && (comparator.compare(element, maximum) < 1);
    }