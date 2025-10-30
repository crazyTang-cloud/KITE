    public Boolean value() throws Exception {
        final Object firstValue = first.value();
        final Object secondValue = second.value();
        return firstValue == secondValue
            || firstValue != null && firstValue.equals(secondValue);
    }