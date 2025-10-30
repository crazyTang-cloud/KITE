    public boolean isCircular() {
        for (AlignedSequence<C> s : list) {
            if (s.isCircular()) {
                return true;
            }
        }
        return false;
    }