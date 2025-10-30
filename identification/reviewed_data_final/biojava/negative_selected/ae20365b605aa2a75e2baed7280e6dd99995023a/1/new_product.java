    public boolean isCircular() {
        for (AlignedSequence<S, C> s : list) {
            if (s.isCircular()) {
                return true;
            }
        }
        return false;
    }