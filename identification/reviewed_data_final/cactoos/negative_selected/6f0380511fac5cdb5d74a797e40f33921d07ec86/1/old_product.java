    public Boolean asValue() throws Exception {
        final Iterator<Scalar<Boolean>> iterator = this.iterable.iterator();
        return this.disjunction(iterator, false);
    }