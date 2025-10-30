    public int countFor(String name) {
        return counters.getOrDefault(name, 0);
    }