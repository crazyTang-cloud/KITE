	private void test(OverWindowFrame[] frames, GenericRow[] expect) throws Exception {
		operator = new BufferDataOverWindowOperator(MEMORY_SIZE, frames, comparator, true) {
			{
				output = new NonBufferOverWindowOperatorTest.ConsumerOutput(new Consumer<BaseRow>() {
					@Override
					public void accept(BaseRow r) {
						collect.add(GenericRow.of(r.getInt(0), r.getLong(1),
								r.getLong(2), r.getLong(3), r.getLong(4)));
					}
				});
			}

			@Override
			public ClassLoader getUserCodeClassloader() {
				return Thread.currentThread().getContextClassLoader();
			}

			@Override
			public StreamConfig getOperatorConfig() {
				StreamConfig conf = mock(StreamConfig.class);
				when(conf.<BaseRow>getTypeSerializerIn1(getUserCodeClassloader()))
						.thenReturn(inputSer);
				return conf;
			}

			@Override
			public StreamTask<?, ?> getContainingTask() {
				StreamTask task = mock(StreamTask.class);
				Environment env = mock(Environment.class);
				when(task.getEnvironment()).thenReturn(env);
				when(env.getMemoryManager()).thenReturn(memoryManager);
				when(env.getIOManager()).thenReturn(ioManager);
				return task;
			}

			@Override
			public StreamingRuntimeContext getRuntimeContext() {
				return mock(StreamingRuntimeContext.class);
			}
		};
		operator.open();
		addRow(0, 1L, 4L); /* 1 **/
		addRow(0, 1L, 1L); /* 2 **/
		addRow(0, 1L, 1L); /* 3 **/
		addRow(0, 1L, 1L); /* 4 **/
		addRow(1, 5L, 2L); /* 5 **/
		addRow(2, 5L, 4L); /* 6 **/
		addRow(2, 6L, 2L); /* 7 **/
		addRow(2, 6L, 2L); /* 8 **/
		addRow(2, 6L, 2L); /* 9 **/
		operator.endInput();
		GenericRow[] outputs = this.collect.toArray(new GenericRow[0]);
		Assert.assertArrayEquals(expect, outputs);
		operator.close();
	}