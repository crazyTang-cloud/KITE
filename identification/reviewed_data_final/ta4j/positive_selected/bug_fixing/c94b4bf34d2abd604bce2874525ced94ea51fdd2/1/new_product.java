    public TADecimal getValue(int index) {
        return bbm.getValue(index).plus(indicator.getValue(index).multipliedBy(TADecimal.TWO));
    }