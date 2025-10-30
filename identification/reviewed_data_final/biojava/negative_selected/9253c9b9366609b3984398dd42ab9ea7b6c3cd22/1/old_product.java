    public int getSequenceIndexAt(int alignmentIndex) {
        if (sequenceFromAlignment == null) {
            sequenceFromAlignment = new int[length];
            int a = 1, s = numBefore + 1;
            for (int i = 0; i < getStart().getPosition(); i++, a++) {
                sequenceFromAlignment[a - 1] = s;
            }
            for (; a <= length; a++) {
                if (s < getEnd().getPosition() && !isGap(a)) {
                    s++;
                }
                sequenceFromAlignment[a - 1] = s;
            }
        }
        return sequenceFromAlignment[alignmentIndex - 1];
    }