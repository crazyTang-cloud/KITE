    public void testUnmodifiable() {
        setupSet();
        verifyUnmodifiable(set);
        verifyUnmodifiable(set.headSet((E) new Integer(1)));
        verifyUnmodifiable(set.tailSet((E) new Integer(1)));
        verifyUnmodifiable(set.subSet((E) new Integer(1), (E) new Integer(3)));
    }