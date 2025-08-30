    public boolean checkForReloading(Object data)
    {
        boolean sendEvent = false;
        synchronized (this)
        {
            if (!isInReloadingState())
            {
                if (getDetector().isReloadingRequired())
                {
                    sendEvent = true;
                    reloadingState = true;
                }
            }
        }

        if (sendEvent)
        {
            listeners.fire().reloadingRequired(new ReloadingEvent(this, data));
            return true;
        }
        return false;
    }