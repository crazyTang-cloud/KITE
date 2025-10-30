    public static SeekableByteChannel buildFromLastSplitSegment(final File lastSegmentFile) throws IOException {
        final String extension = FileNameUtils.getExtension(lastSegmentFile.getCanonicalPath());
        if (!extension.equalsIgnoreCase(ArchiveStreamFactory.ZIP)) {
            throw new IllegalArgumentException("The extension of last zip split segment should be .zip");
        }

        final File parent = lastSegmentFile.getParentFile();
        final String fileBaseName = FileNameUtils.getBaseName(lastSegmentFile.getCanonicalPath());
        final ArrayList<File> splitZipSegments = new ArrayList<>();

        // zip split segments should be like z01,z02....z(n-1) based on the zip specification
        final Pattern pattern = Pattern.compile(Pattern.quote(fileBaseName) + ".[zZ][0-9]+");
        final File[] children = parent.listFiles();
        if (children != null) {
            for (final File file : children) {
                if (!pattern.matcher(file.getName()).matches()) {
                    continue;
                }

                splitZipSegments.add(file);
            }
        }

        Collections.sort(splitZipSegments, new ZipSplitSegmentComparator());
        return forFiles(lastSegmentFile, splitZipSegments);
    }