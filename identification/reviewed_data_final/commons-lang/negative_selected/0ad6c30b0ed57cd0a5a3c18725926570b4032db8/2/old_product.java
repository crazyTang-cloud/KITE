    public boolean contains(T element) {
        if(element == null) {
            return false;
        }
        return (comparator.compare(element, this.minimum) > -1) && (comparator.compare(element, this.maximum) < 1);
    }