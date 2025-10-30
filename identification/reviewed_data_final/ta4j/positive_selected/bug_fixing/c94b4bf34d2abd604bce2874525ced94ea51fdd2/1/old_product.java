    public Double getValue(int index) {
        return bbm.getValue(index).doubleValue() + 2 * indicator.getValue(index).doubleValue();
    }