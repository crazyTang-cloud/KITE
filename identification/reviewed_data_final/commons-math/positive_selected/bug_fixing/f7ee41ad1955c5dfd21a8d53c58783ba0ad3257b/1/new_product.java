    public List<Segment> getSegments() {

        final Line line = (Line) getHyperplane();
        final List<Interval> list = ((IntervalsSet) getRemainingRegion()).asList();
        final List<Segment> segments = new ArrayList<Segment>();

        for (final Interval interval : list) {
            final Vector2D start = line.toSpace(new Vector1D(interval.getLower()));
            final Vector2D end   = line.toSpace(new Vector1D(interval.getUpper()));
            segments.add(new Segment(start, end, line));
        }

        return segments;

    }