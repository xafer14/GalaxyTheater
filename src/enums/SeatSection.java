package enums;

public enum SeatSection {
	MAIN_LOWER("Main Lower"),
	MAIN_UPPER("Main Upper"),
	MEZZANINE("Mezzanine");
	
	private final String displayName;

    SeatSection(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
