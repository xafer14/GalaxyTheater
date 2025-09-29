package enums;

public enum ShowTime {
    EARLY_SHOW("Early Show"),
    LATE_SHOW("Late Show");

	private final String displayName;

    ShowTime(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
