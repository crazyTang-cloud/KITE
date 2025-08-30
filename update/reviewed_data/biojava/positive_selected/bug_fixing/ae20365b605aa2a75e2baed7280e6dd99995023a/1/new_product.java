    public List<AlignedSequence<S, C>> getAlignedSequences(S... sequences) {
        List<AlignedSequence<S, C>> tempList = new ArrayList<AlignedSequence<S, C>>();
        for (S s : sequences) {
            tempList.add(getAlignedSequence(s));
        }
        return Collections.unmodifiableList(tempList);
    }