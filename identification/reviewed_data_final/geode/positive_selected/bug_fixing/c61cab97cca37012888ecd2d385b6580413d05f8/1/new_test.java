  public void testHashCode() throws Exception {
    ExportedLogsSizeInfo sizeDetail1 = new ExportedLogsSizeInfo();
    ExportedLogsSizeInfo sizeDetail2 = new ExportedLogsSizeInfo(8L, 88L, 888L);
    ExportedLogsSizeInfo sizeDetail3 = new ExportedLogsSizeInfo(88L, 8L, 888L);

    assertThat(sizeDetail1.hashCode()).isNotEqualTo(sizeDetail2.hashCode());
    assertThat(sizeDetail1.hashCode()).isNotEqualTo(sizeDetail3.hashCode());
    assertThat(sizeDetail2.hashCode()).isNotEqualTo(sizeDetail3.hashCode());

    assertThat(sizeDetail1.hashCode()).isEqualTo(29791);
    assertThat(sizeDetail2.hashCode()).isEqualTo(41095);
    assertThat(sizeDetail3.hashCode()).isEqualTo(115495);

  }