package sentia.aryamba.clinic_mgmt.common.db;

public enum Gender {
  Male("Male"),
  Female("Female"),
  Other("Other");
  public final String label;

  Gender(String label) {
    this.label = label;
  }
}
