  public ServerState start() {
    if (isStartable()) {
      INSTANCE.compareAndSet(null, this);

      try {
        process = new ControllableProcess(this.controlHandler, new File(getWorkingDirectory()),
            ProcessType.SERVER, isForcing());

        if (!isDisableDefaultServer()) {
          assertPortAvailable(getServerBindAddress(), getServerPort());
        }

        SystemFailure.setExitOK(true);

        ProcessLauncherContext.set(isRedirectingOutput(), getOverriddenDefaults(),
            new StartupStatusListener() {
              @Override
              public void setStatus(final String statusMessage) {
                debug("Callback setStatus(String) called with message (%1$s)...", statusMessage);
                ServerLauncher.this.statusMessage = statusMessage;
              }
            });

        try {
          final Properties gemfireProperties = getDistributedSystemProperties(getProperties());
          this.cache = createCache(gemfireProperties);

          // Set the resource manager options
          if (this.criticalHeapPercentage != null) {
            this.cache.getResourceManager().setCriticalHeapPercentage(getCriticalHeapPercentage());
          }
          if (this.evictionHeapPercentage != null) {
            this.cache.getResourceManager().setEvictionHeapPercentage(getEvictionHeapPercentage());
          }
          if (this.criticalOffHeapPercentage != null) {
            this.cache.getResourceManager()
                .setCriticalOffHeapPercentage(getCriticalOffHeapPercentage());
          }
          if (this.evictionOffHeapPercentage != null) {
            this.cache.getResourceManager()
                .setEvictionOffHeapPercentage(getEvictionOffHeapPercentage());
          }

          this.cache.setIsServer(true);
          startCacheServer(this.cache);
          assignBuckets(this.cache);
          rebalance(this.cache);
        } finally {
          ProcessLauncherContext.remove();
        }

        debug("Running Server on (%1$s) in (%2$s) as (%2$s)...", getId(), getWorkingDirectory(),
            getMember());
        this.running.set(true);

        return new ServerState(this, Status.ONLINE);
      } catch (AuthenticationRequiredException e) {
        failOnStart(e);
        throw new AuthenticationRequiredException(
            "user/password required. Please start your server with --user and --password. "
                + e.getMessage());
      } catch (GemFireSecurityException e) {
        failOnStart(e);
        throw new GemFireSecurityException(e.getMessage());
      } catch (IOException e) {
        failOnStart(e);
        throw new RuntimeException(LocalizedStrings.Launcher_Command_START_IO_ERROR_MESSAGE
            .toLocalizedString(getServiceName(), getWorkingDirectory(), getId(), e.getMessage()),
            e);
      } catch (FileAlreadyExistsException e) {
        failOnStart(e);
        throw new RuntimeException(
            LocalizedStrings.Launcher_Command_START_PID_FILE_ALREADY_EXISTS_ERROR_MESSAGE
                .toLocalizedString(getServiceName(), getWorkingDirectory(), getId()),
            e);
      } catch (PidUnavailableException e) {
        failOnStart(e);
        throw new RuntimeException(
            LocalizedStrings.Launcher_Command_START_PID_UNAVAILABLE_ERROR_MESSAGE.toLocalizedString(
                getServiceName(), getId(), getWorkingDirectory(), e.getMessage()),
            e);
      } catch (RuntimeException | Error e) {
        failOnStart(e);
        throw e;
      } catch (Exception e) {
        failOnStart(e);
        throw new RuntimeException(e);
      } finally {
        this.starting.set(false);
      }
    } else {
      throw new IllegalStateException(
          LocalizedStrings.Launcher_Command_START_SERVICE_ALREADY_RUNNING_ERROR_MESSAGE
              .toLocalizedString(getServiceName(), getWorkingDirectory(), getId()));
    }
  }