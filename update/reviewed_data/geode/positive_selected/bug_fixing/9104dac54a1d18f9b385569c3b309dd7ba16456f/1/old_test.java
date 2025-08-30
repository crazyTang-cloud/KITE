  public void defaultValues() throws Exception {
    ResultCollector resultCollector = mock(ResultCollector.class);
    doReturn(resultCollector).when(command).executeFunction(any(), any(), any(Set.class));
    when(resultCollector.getResult()).thenReturn(Collections.emptyList());
    DistributedSystemMXBean dsMBean = mock(DistributedSystemMXBean.class);
    doReturn(dsMBean).when(command).getDSMBean(any());
    doReturn(Collections.singleton(mock(DistributedMember.class))).when(command).findMembers(any(),
        any());
    doReturn(true).when(command).verifyDistributedRegionMbean(any(), any());
    when(service.getDistributedRegionMXBean(any())).thenReturn(null);

    parser.executeCommandWithInstance(command, "create region --name=A --type=REPLICATE");
    ArgumentCaptor<RegionFunctionArgs> argsCaptor =
        ArgumentCaptor.forClass(RegionFunctionArgs.class);
    verify(command).executeFunction(any(), argsCaptor.capture(), any(Set.class));
    RegionFunctionArgs args = argsCaptor.getValue();

    assertThat(args.getRegionPath()).isEqualTo("/A");
    assertThat(args.getRegionShortcut()).isEqualTo(RegionShortcut.REPLICATE);
    assertThat(args.getTemplateRegion()).isNull();
    assertThat(args.isIfNotExists()).isFalse();
    assertThat(args.getKeyConstraint()).isNull();
    assertThat(args.getValueConstraint()).isNull();
    assertThat(args.isStatisticsEnabled()).isNull();

    ExpirationAttrs empty = new ExpirationAttrs(null, null);
    assertThat(args.getEntryExpirationIdleTime()).isEqualTo(empty);
    assertThat(args.getEntryExpirationTTL()).isEqualTo(empty);
    assertThat(args.getRegionExpirationIdleTime()).isEqualTo(empty);
    assertThat(args.getRegionExpirationTTL()).isEqualTo(empty);

    assertThat(args.getDiskStore()).isNull();
    assertThat(args.isDiskSynchronous()).isNull();
    assertThat(args.isEnableAsyncConflation()).isNull();
    assertThat(args.isEnableSubscriptionConflation()).isNull();
    assertThat(args.getCacheListeners()).isEmpty();
    assertThat(args.getCacheLoader()).isNull();
    assertThat(args.getCacheWriter()).isNull();
    assertThat(args.getAsyncEventQueueIds()).isEmpty();
    assertThat(args.getGatewaySenderIds()).isEmpty();
    assertThat(args.isConcurrencyChecksEnabled()).isNull();
    assertThat(args.isCloningEnabled()).isNull();
    assertThat(args.isMcastEnabled()).isNull();
    assertThat(args.getConcurrencyLevel()).isNull();
    assertThat(args.getPartitionArgs()).isNotNull();
    assertThat(args.getEvictionMax()).isNull();
    assertThat(args.getCompressor()).isNull();
    assertThat(args.isOffHeap()).isNull();
    assertThat(args.getRegionAttributes()).isNull();
  }