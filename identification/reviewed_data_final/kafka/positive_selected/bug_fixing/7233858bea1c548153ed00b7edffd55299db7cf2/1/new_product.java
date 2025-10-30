    public final TopologyBuilder addProcessor(String name, ProcessorSupplier supplier, String... parentNames) {
        if (nodeNames.contains(name))
            throw new TopologyException("Processor " + name + " is already added.");

        if (parentNames != null) {
            for (String parent : parentNames) {
                if (parent.equals(name)) {
                    throw new TopologyException("Processor " + name + " cannot be a parent of itself.");
                }
                if (!nodeNames.contains(parent)) {
                    throw new TopologyException("Parent processor " + parent + " is not added yet.");
                }
            }
        }

        nodeNames.add(name);
        nodeFactories.add(new ProcessorNodeFactory(name, parentNames, supplier));
        return this;
    }