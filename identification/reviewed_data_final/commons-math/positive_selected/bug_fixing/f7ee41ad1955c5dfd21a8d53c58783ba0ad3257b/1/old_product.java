    public List<Vector2D[]> getSegments() {

        final Line line = (Line) getHyperplane();
        final List<Interval> list = ((IntervalsSet) getRemainingRegion()).asList();
        final List<Vector2D[]> segments = new ArrayList<Vector2D[]>();

        for (final Interval interval : list) {
            final Vector2D start = line.toSpace(new Vector1D(interval.getLower()));
            final Vector2D end   = line.toSpace(new Vector1D(interval.getUpper()));
            segments.add(new Vector2D[] { start, end });
        }

        return segments;

    }