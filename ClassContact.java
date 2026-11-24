class Contact implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int userId;
    public String name;
    public String phone;
    public String email;
    public String groupName;
    public boolean isDeleted;
    public long deletedAt;

    public Contact(int id, String name, String phone, String email, String groupName, boolean isDeleted, long deletedAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.groupName = groupName;
        this.isDeleted = isDeleted;
        this.deletedAt = deletedAt;
    }

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "??";
        String clean = name.trim();
        int spaceIdx = clean.indexOf(' ');
        if (spaceIdx > 0 && spaceIdx < clean.length() - 1) {
            return ("" + clean.charAt(0) + clean.charAt(spaceIdx + 1)).toUpperCase();
        }
        return clean.substring(0, Math.min(2, clean.length())).toUpperCase();
    }
}