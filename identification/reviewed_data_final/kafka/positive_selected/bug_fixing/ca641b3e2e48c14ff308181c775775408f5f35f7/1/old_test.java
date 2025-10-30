    public void equalsAndHashcodeShouldBeValidForNegativeCases() {
        verifyInEquality(SessionWindows.with(9), SessionWindows.with(1));

        verifyInEquality(SessionWindows.with(1).grace(9), SessionWindows.with(1).grace(6));

        verifyInEquality(SessionWindows.with(1).until(9), SessionWindows.with(1).until(7));

        verifyInEquality(SessionWindows.with(2).grace(6).until(7), SessionWindows.with(1).grace(6).until(7));

        verifyInEquality(SessionWindows.with(1).grace(0).until(7), SessionWindows.with(1).grace(6).until(7));

        verifyInEquality(SessionWindows.with(1).grace(6).until(70), SessionWindows.with(1).grace(6).until(7));
    }