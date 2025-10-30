    public List<AlignedSequence<C>> getAlignedSequences(S... sequences) {
        List<AlignedSequence<C>> tempList = new ArrayList<AlignedSequence<C>>();
        for (S s : sequences) {
            tempList.add(getAlignedSequence(s));
        }
        return Collections.unmodifiableList(tempList);
    }