    public boolean equals(Object object) {
        if (object == this) {
            return true;
        }
        if (object instanceof SummaryStatistics == false) {
            return false;
        }
        SummaryStatistics stat = (SummaryStatistics)object;
        return MathUtils.equals(stat.getGeometricMean(), getGeometricMean()) &&
               MathUtils.equals(stat.getMax(),           getMax())           &&
               MathUtils.equals(stat.getMean(),          getMean())          &&
               MathUtils.equals(stat.getMin(),           getMin())           &&
               MathUtils.equals(stat.getN(),             getN())             &&
               MathUtils.equals(stat.getSum(),           getSum())           &&
               MathUtils.equals(stat.getSumsq(),         getSumsq())         &&
               MathUtils.equals(stat.getVariance(),      getVariance());
    }