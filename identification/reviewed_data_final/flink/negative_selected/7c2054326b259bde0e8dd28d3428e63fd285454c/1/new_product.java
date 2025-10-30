	public FlinkTopology createTopology() {
		this.stormTopology = this.stormBuilder.createTopology();

		final FlinkTopology env = new FlinkTopology();
		env.setParallelism(1);

		final HashMap<String, HashMap<String, DataStream>> availableInputs = new HashMap<String, HashMap<String, DataStream>>();

		for (final Entry<String, IRichSpout> spout : this.spouts.entrySet()) {
			final String spoutId = spout.getKey();
			final IRichSpout userSpout = spout.getValue();

			final FlinkOutputFieldsDeclarer declarer = new FlinkOutputFieldsDeclarer();
			userSpout.declareOutputFields(declarer);
			final HashMap<String,Fields> sourceStreams = declarer.outputStreams;
			this.outputStreams.put(spoutId, sourceStreams);
			declarers.put(spoutId, declarer);

			final SpoutWrapper spoutWrapper = new SpoutWrapper(userSpout);
			spoutWrapper.setStormTopology(stormTopology);

			DataStreamSource source;
			final HashMap<String, DataStream> outputStreams = new HashMap<String, DataStream>();
			if (sourceStreams.size() == 1) {
				final String outputStreamId = (String) sourceStreams.keySet().toArray()[0];
				source = env.addSource(spoutWrapper, spoutId,
						declarer.getOutputType(outputStreamId));
				outputStreams.put(outputStreamId, source);
			} else {
				source = env.addSource(spoutWrapper, spoutId,
						TypeExtractor.getForClass(SplitStreamType.class));
				SplitStream splitSource = source.split(new StormStreamSelector());

				for (String streamId : sourceStreams.keySet()) {
					outputStreams.put(streamId, splitSource.select(streamId));
				}
			}
			availableInputs.put(spoutId, outputStreams);

			int dop = 1;
			final ComponentCommon common = stormTopology.get_spouts().get(spoutId).get_common();
			if (common.is_set_parallelism_hint()) {
				dop = common.get_parallelism_hint();
				source.setParallelism(dop);
			} else {
				common.set_parallelism_hint(1);
			}
			env.increaseNumberOfTasks(dop);
		}

		final HashMap<String, IRichBolt> unprocessedBolts = new HashMap<String, IRichBolt>();
		unprocessedBolts.putAll(this.bolts);

		final HashMap<String, Set<Entry<GlobalStreamId, Grouping>>> unprocessdInputsPerBolt =
				new HashMap<String, Set<Entry<GlobalStreamId, Grouping>>>();

		/* Because we do not know the order in which an iterator steps over a set, we might process a consumer before
		 * its producer
		 * ->thus, we might need to repeat multiple times
		 */
		boolean makeProgress = true;
		while (unprocessedBolts.size() > 0) {
			if (!makeProgress) {
				throw new RuntimeException(
						"Unable to build Topology. Could not connect the following bolts: "
								+ unprocessedBolts.keySet());
			}
			makeProgress = false;

			final Iterator<Entry<String, IRichBolt>> boltsIterator = unprocessedBolts.entrySet().iterator();
			while (boltsIterator.hasNext()) {

				final Entry<String, IRichBolt> bolt = boltsIterator.next();
				final String boltId = bolt.getKey();
				final IRichBolt userBolt = bolt.getValue();

				final ComponentCommon common = stormTopology.get_bolts().get(boltId).get_common();

				Set<Entry<GlobalStreamId, Grouping>> unprocessedInputs = unprocessdInputsPerBolt.get(boltId);
				if (unprocessedInputs == null) {
					unprocessedInputs = new HashSet<Entry<GlobalStreamId, Grouping>>();
					unprocessedInputs.addAll(common.get_inputs().entrySet());
					unprocessdInputsPerBolt.put(boltId, unprocessedInputs);
				}

				// connect each available producer to the current bolt
				final Iterator<Entry<GlobalStreamId, Grouping>> inputStreamsIterator = unprocessedInputs.iterator();
				while (inputStreamsIterator.hasNext()) {

					final Entry<GlobalStreamId, Grouping> stormInputStream = inputStreamsIterator.next();
					final String producerId = stormInputStream.getKey().get_componentId();
					final String inputStreamId = stormInputStream.getKey().get_streamId();

					final HashMap<String, DataStream> producer = availableInputs.get(producerId);
					if (producer != null) {
						makeProgress = true;

						DataStream inputStream = producer.get(inputStreamId);
						if (inputStream != null) {
							final FlinkOutputFieldsDeclarer declarer = new FlinkOutputFieldsDeclarer();
							userBolt.declareOutputFields(declarer);
							final HashMap<String, Fields> boltOutputStreams = declarer.outputStreams;
							this.outputStreams.put(boltId, boltOutputStreams);
							this.declarers.put(boltId, declarer);

							// if producer was processed already
							final Grouping grouping = stormInputStream.getValue();
							if (grouping.is_set_shuffle()) {
								// Storm uses a round-robin shuffle strategy
								inputStream = inputStream.rebalance();
							} else if (grouping.is_set_fields()) {
								// global grouping is emulated in Storm via an empty fields grouping list
								final List<String> fields = grouping.get_fields();
								if (fields.size() > 0) {
									FlinkOutputFieldsDeclarer prodDeclarer = this.declarers.get(producerId);
									if (producer.size() == 1) {
										inputStream = inputStream.keyBy(prodDeclarer
												.getGroupingFieldIndexes(inputStreamId,
														grouping.get_fields()));
									} else {
										inputStream = inputStream
												.keyBy(new SplitStreamTypeKeySelector(
														inputStream.getType(),
														prodDeclarer.getGroupingFieldIndexes(
																inputStreamId,
																grouping.get_fields())));
									}
								} else {
									inputStream = inputStream.global();
								}
							} else if (grouping.is_set_all()) {
								inputStream = inputStream.broadcast();
							} else if (!grouping.is_set_local_or_shuffle()) {
								throw new UnsupportedOperationException(
										"Flink only supports (local-or-)shuffle, fields, all, and global grouping");
							}

							final SingleOutputStreamOperator outputStream;
							final BoltWrapper boltWrapper;
							if (boltOutputStreams.size() < 2) { // single output stream or sink
								String outputStreamId = null;
								if (boltOutputStreams.size() == 1) {
									outputStreamId = (String) boltOutputStreams.keySet().toArray()[0];
								}
								final TypeInformation<?> outType = declarer
										.getOutputType(outputStreamId);

								boltWrapper = new BoltWrapper(userBolt, this.outputStreams
										.get(producerId).get(inputStreamId));
								outputStream = inputStream.transform(boltId, outType, boltWrapper);

								if (outType != null) {
									// only for non-sink nodes
									final HashMap<String, DataStream> op = new HashMap<String, DataStream>();
									op.put(outputStreamId, outputStream);
									availableInputs.put(boltId, op);
								}
							} else {
								final TypeInformation<?> outType = TypeExtractor
										.getForClass(SplitStreamType.class);

								boltWrapper = new BoltWrapper(userBolt, this.outputStreams.get(producerId).get(inputStreamId));
								outputStream = inputStream.transform(boltId, outType, boltWrapper);

								final SplitStream splitStreams = outputStream
										.split(new StormStreamSelector());

								final HashMap<String, DataStream> op = new HashMap<String, DataStream>();
								for (String outputStreamId : boltOutputStreams.keySet()) {
									op.put(outputStreamId, splitStreams.select(outputStreamId));
								}
								availableInputs.put(boltId, op);
							}
							boltWrapper.setStormTopology(stormTopology);

							int dop = 1;
							if (common.is_set_parallelism_hint()) {
								dop = common.get_parallelism_hint();
								outputStream.setParallelism(dop);
							} else {
								common.set_parallelism_hint(1);
							}
							env.increaseNumberOfTasks(dop);

							inputStreamsIterator.remove();
						} else {
							throw new RuntimeException("Cannot connect '" + boltId + "' to '"
									+ producerId + "'. Stream '" + inputStreamId + "' not found.");
						}
					}
				}

				if (unprocessedInputs.size() == 0) {
					// all inputs are connected; processing bolt completed
					boltsIterator.remove();
				}
			}
		}
		return env;
	}