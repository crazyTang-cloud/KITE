    public Builder setMemberName(final String memberName) {
      if (StringUtils.isEmpty(StringUtils.trim(memberName))) {
        throw new IllegalArgumentException(
            LocalizedStrings.Launcher_Builder_MEMBER_NAME_ERROR_MESSAGE
                .toLocalizedString("Server"));
      }
      this.memberName = memberName;
      return this;
    }