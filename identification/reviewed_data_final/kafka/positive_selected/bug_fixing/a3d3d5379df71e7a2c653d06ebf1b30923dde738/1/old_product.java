    public Map<Integer, TopicsInfo> topicGroups() {
        Map<Integer, TopicsInfo> topicGroups = new HashMap<>();

        if (nodeGroups == null)
            nodeGroups = makeNodeGroups();

        for (Map.Entry<Integer, Set<String>> entry : nodeGroups.entrySet()) {
            Set<String> sourceTopics = new HashSet<>();
            Set<String> stateNames = new HashSet<>();
            for (String node : entry.getValue()) {
                // if the node is a source node, add to the source topics
                String[] topics = nodeToTopics.get(node);
                if (topics != null)
                    sourceTopics.addAll(Arrays.asList(topics));

                // if the node is connected to a state, add to the state topics
                for (StateStoreFactory stateFactory : stateFactories.values()) {

                    if (stateFactory.isInternal && stateFactory.users.contains(node)) {
                        stateNames.add(stateFactory.supplier.name());
                    }
                }
            }
            topicGroups.put(entry.getKey(), new TopicsInfo(
                    Collections.unmodifiableSet(sourceTopics),
                    Collections.unmodifiableSet(stateNames)));
        }

        return Collections.unmodifiableMap(topicGroups);
    }