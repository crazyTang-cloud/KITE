    public String asString() throws IOException {
        final StringBuilder builder = new StringBuilder(this.length);
        final int bound = this.characters.size();
        for (int index = 0; index < this.length; index = index + 1) {
            builder.append(this.characters.get(this.random.nextInt(bound)));
        }
        return builder.toString();
    }