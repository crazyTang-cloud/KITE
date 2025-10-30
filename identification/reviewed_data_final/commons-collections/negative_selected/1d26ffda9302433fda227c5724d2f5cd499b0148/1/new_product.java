    public int andCardinality(BloomFilter other) {
        if (other instanceof CountingBloomFilter) {
            Set<Integer> result = new HashSet<>( counts.keySet());
            result.retainAll( ((CountingBloomFilter)other).counts.keySet() );
            return result.size();
        }
        return super.andCardinality(other);
    }