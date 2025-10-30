    public void setFields(int[] sourceFieldIndices, Class<? extends Value>[] fieldTypes) {
        Preconditions.checkNotNull(fieldTypes);
        Preconditions.checkArgument(sourceFieldIndices.length == fieldTypes.length,
                "Number of field indices and field types must match.");

        for (int i : sourceFieldIndices) {
            if ( i < 0) {
                throw new IllegalArgumentException("Field indices must not be smaller than zero.");
            }
        }

        int largestFieldIndex = Ints.max(sourceFieldIndices);
        this.fieldIncluded = new boolean[largestFieldIndex + 1];
        ArrayList<Class<? extends Value>> types = new ArrayList<Class<? extends Value>>();

        // check if we support parsers for these types
        for (int i = 0; i < fieldTypes.length; i++) {
            Class<? extends Value> type = fieldTypes[i];

            if (type != null) {
                if (FieldParser.getParserForType(type) == null) {
                    throw new IllegalArgumentException("The type '" + type.getName() + "' is not supported for the CSV input format.");
                }
                types.add(type);
                fieldIncluded[sourceFieldIndices[i]] = true;
            }
        }

        @SuppressWarnings("unchecked")
        Class<? extends Value>[] denseTypeArray = (Class<? extends Value>[]) types.toArray(new Class[types.size()]);
        this.fieldTypes = denseTypeArray;
    }