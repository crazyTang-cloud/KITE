    public Iterator<ZipArchiveEntry> getEntries(String name) {
        List<ZipArchiveEntry> entriesOfThatName = nameMap.get(name);
        return entriesOfThatName != null ? entriesOfThatName.iterator()
            : Collections.<ZipArchiveEntry>emptyList().iterator();
    }