package competition;

/**
 * Represents a person's full name with first, middle, and last parts.
 * Required by the Wolverhampton spec (Competitor must use a Name class).
 */
public class Name {

    private String firstName;
    private String middleName;
    private String lastName;

    /**
     * Constructor with all three name parts.
     * @param firstName  first name
     * @param middleName middle name (can be empty)
     * @param lastName   last name
     */
    public Name(String firstName, String middleName, String lastName) {
        this.firstName  = firstName;
        this.middleName = middleName == null ? "" : middleName;
        this.lastName   = lastName;
    }

    /**
     * Constructor without middle name.
     * @param firstName first name
     * @param lastName  last name
     */
    public Name(String firstName, String lastName) {
        this(firstName, "", lastName);
    }

    // ── Getters ──────────────────────────────────────────────

    /** @return first name */
    public String getFirstName()  { return firstName; }

    /** @return middle name (may be empty) */
    public String getMiddleName() { return middleName; }

    /** @return last name */
    public String getLastName()   { return lastName; }

    /**
     * Returns the full name as a single string.
     * Omits the middle name if it is empty.
     * @return full name
     */
    public String getFullName() {
        if (middleName.isEmpty()) return firstName + " " + lastName;
        return firstName + " " + middleName + " " + lastName;
    }

    /**
     * Returns initials derived from the name parts.
     * e.g. "Alice Jane Green" → "AJG"
     * @return initials string
     */
    public String getInitials() {
        String ini = String.valueOf(firstName.charAt(0));
        if (!middleName.isEmpty()) ini += middleName.charAt(0);
        ini += lastName.charAt(0);
        return ini.toUpperCase();
    }

    // ── Setters ──────────────────────────────────────────────
    /** @param firstName new first name */
    public void setFirstName(String firstName)   { this.firstName  = firstName; }

    /** @param middleName new middle name */
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    /** @param lastName new last name */
    public void setLastName(String lastName)     { this.lastName   = lastName; }

    @Override
    public String toString() { return getFullName(); }
}