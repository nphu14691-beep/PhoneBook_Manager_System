import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PhonebookTest {

    // TC01: Login with valid credentials
    @Test
    void TC01_ValidLogin() {
        ContactDAO dao = new ContactDAO();

        String username = "junit_test_user";

        LocalStorage.users.put(username, "123456");
        try {
            int result = dao.loginAndGetUserId(
                username, "123456"
            );

            assertTrue(result > 0);
        } finally {
            LocalStorage.users.remove(username);
        }
    }

    // TC02: Login with invalid password
    @Test
    void TC02_InvalidLogin() {
        ContactDAO dao = new ContactDAO();

        String username = "junit_test_user";

        LocalStorage.users.put(username, "123456");
        try {
            int result = dao.loginAndGetUserId(
                username, "wrongpass"
            );

            assertEquals(-1, result);
        } finally {
            LocalStorage.users.remove(username);
        }
    }
// TC03: Register a new account
@Test
void TC03_RegisterAccount() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_register_user_" 
            + System.nanoTime();
    String password = "123456";

    try {
        String result = dao.registerUserWithDetail(
            username, password
        );

        assertEquals("OK", result);

        assertTrue(
            LocalStorage.users.containsKey(username)
        );

        assertEquals(
            password, LocalStorage.users.get(username)
        );

    } finally {
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC04: Register with an existing username
@Test
void TC04_DuplicateUsername() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_duplicate_user";
    String oldPassword = "123456";
    String newPassword = "654321";

    String previous = LocalStorage.users.put(
        username, oldPassword
    );

    try {
        String result = dao.registerUserWithDetail(
            username, newPassword
        );

        assertEquals(
            "Username '" + username + "' is already taken!",
            result
        );

        assertEquals(
            oldPassword,
            LocalStorage.users.get(username)
        );

    } finally {
        if (previous == null) {
            LocalStorage.users.remove(username);
        } else {
            LocalStorage.users.put(username, previous);
        }
    }
}
 // TC05: Register with an invalid password
// Reason for failure: The registerUserWithDetail() method
// in ContactDAO does not validate the minimum password length,
// allowing accounts with fewer than 4 password characters
// to be created successfully.

 @Test
void TC05_InvalidPassword() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_invalid_password_user_"
            + System.nanoTime();
    String password = "123";

    try {
        String result = dao.registerUserWithDetail(
            username, password
        );

        assertNotEquals("OK", result);

        assertFalse(
            LocalStorage.users.containsKey(username)
        );

    } finally {
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC06: Reset user password
@Test
void TC06_ResetPassword() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_reset_user_"
            + System.nanoTime();
    String oldPassword = "123456";
    String newPassword = "654321";

    LocalStorage.loadData();
    LocalStorage.users.put(username, oldPassword);

    try {
        boolean result = dao.resetPassword(
            username, newPassword
        );

        assertTrue(result);

        assertEquals(
            newPassword,
            LocalStorage.users.get(username)
        );

        assertTrue(
            dao.loginAndGetUserId(
                username, newPassword
            ) > 0
        );

        assertEquals(
            -1,
            dao.loginAndGetUserId(
                username, oldPassword
            )
        );

    } finally {
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC07: Add a new contact
@Test
void TC07_AddContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_add_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        dao.insert(userId, contact);

        Contact saved = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        assertNotNull(saved);
        assertTrue(saved.id > 0);
        assertEquals(userId, saved.userId);
        assertEquals("John Smith", saved.name);
        assertEquals("0912345678", saved.phone);
        assertEquals("john@gmail.com", saved.email);
        assertEquals("Friends", saved.groupName);
        assertFalse(saved.isDeleted);

    } finally {
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC08: Add contact with an invalid phone number
// Reason for failure: The insert() method in ContactDAO
// does not validate phone numbers, allowing contacts
// with invalid phone numbers to be saved.


@Test
void TC08_InvalidPhoneNumber() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_invalid_phone_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "David Smith",
        "09123abc78",
        "david@gmail.com",
        "Family",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        dao.insert(userId, contact);

        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        assertFalse(
            exists,
            "Invalid phone number must not be saved"
        );

    } finally {
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC09: Edit an existing contact
@Test
void TC09_EditContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_edit_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "brian deep",
        "0912345678",
        "brian@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        dao.insert(userId, contact);

        // Modify contact information
        contact.name = "brian David";
        contact.phone = "01111111119";
        contact.email = "briandavid@gmail.com";
        contact.groupName = "Work";

        dao.update(contact);

        // Retrieve the updated contact
        Contact updated = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        assertNotNull(updated);

        assertEquals("brian David", updated.name);
        assertEquals("01111111119", updated.phone);
        assertEquals("briandavid@gmail.com", updated.email);
        assertEquals("Work", updated.groupName);

    } finally {
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC10: Delete an existing contact
@Test
void TC10_DeleteContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_delete_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "brian David",
        "01111111119",
        "briandavid@gmail.com",
        "Work",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a temporary contact
        dao.insert(userId, contact);

        // Move the contact to the trash
        dao.updateTrashStatus(contact.id, true);

        // Check the active contact list
        boolean existsInContacts = 
                dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        assertFalse(existsInContacts);

        // Check the trash
        Contact deleted = dao.fetchContacts(userId, true)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        assertNotNull(deleted);
        assertTrue(deleted.isDeleted);
        assertTrue(deleted.deletedAt > 0);

    } finally {
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC11: Search contacts by name
@Test
void TC11_SearchContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_search_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0987654321",
        "david@gmail.com", "Family", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert sample contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);

        String keyword = "John";

        // Retrieve and filter contacts by name
        java.util.List<Contact> results =
                dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.name.toLowerCase()
                    .contains(keyword.toLowerCase()))
                .collect(
                    java.util.stream.Collectors.toList()
                );

        assertEquals(1, results.size());

        assertEquals(
            "John Smith",
            results.get(0).name
        );

        assertTrue(
            results.stream().noneMatch(
                c -> c.name.equals("David Brown")
            )
        );

    } finally {
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC12: Filter contacts by group
@Test
void TC12_FilterContactByGroup() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_filter_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Family", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0987654321",
        "david@gmail.com", "Friends", false, 0
    );

    Contact contact3 = new Contact(
        0, "Brian David", "01111111119",
        "brian@gmail.com", "Work", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert contacts from different groups
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);
        dao.insert(userId, contact3);

        String selectedGroup = "Family";

        // Filter contacts by the selected group
        java.util.List<Contact> results =
                dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> selectedGroup.equals(
                    c.groupName
                ))
                .collect(
                    java.util.stream.Collectors.toList()
                );

        // Verify the filtered results
        assertEquals(1, results.size());

        assertEquals(
            "John Smith", results.get(0).name
        );

        assertTrue(
            results.stream().allMatch(
                c -> selectedGroup.equals(c.groupName)
            )
        );

    } finally {
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.contacts.remove(contact3);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC13: Restore a deleted contact
@Test
void TC13_RestoreContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_restore_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "brian David",
        "01111111119",
        "briandavid@gmail.com",
        "Work",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a temporary contact
        dao.insert(userId, contact);

        // Move the contact to the trash
        dao.updateTrashStatus(contact.id, true);

        assertTrue(contact.isDeleted);

        assertTrue(
            dao.fetchContacts(userId, true)
                .stream()
                .anyMatch(c -> c.id == contact.id)
        );

        // Restore the deleted contact
        dao.updateTrashStatus(contact.id, false);

        // Verify the active contact list
        Contact restored = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        assertNotNull(restored);
        assertFalse(restored.isDeleted);
        assertEquals(0L, restored.deletedAt);

        // Verify that the contact is no longer in the trash
        boolean existsInTrash =
                dao.fetchContacts(userId, true)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        assertFalse(existsInTrash);

    } finally {
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC14: Detect contacts with duplicate phone numbers
@Test
void TC14_DuplicateContactDetection() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_duplicate_contact_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0912345678",
        "david@gmail.com", "Family", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert contacts with duplicate phone numbers
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);

        // Retrieve the contact list
        java.util.List<Contact> contacts =
                dao.fetchContacts(userId, false);

        // Count contacts with the same phone number
        long duplicateCount = contacts.stream()
                .filter(c -> "0912345678".equals(c.phone))
                .count();

        // Verify duplicate contact data
        assertEquals(2L, duplicateCount);

        assertNotEquals(contact1.id, contact2.id);

    } finally {
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC15: Verify persistent data storage
@Test
void TC15_DataPersistence() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    // Back up the original data in memory
    java.util.Map<String, String> originalUsers =
            new java.util.LinkedHashMap<>(LocalStorage.users);

    java.util.List<Contact> originalContacts =
            new java.util.ArrayList<>(LocalStorage.contacts);

    int oldNextId = LocalStorage.nextContactId;

    String username = "junit_storage_user_"
            + System.nanoTime();

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        // Create a temporary account
        LocalStorage.users.put(username, "123456");

        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert and save contact data
        dao.insert(userId, contact);
        LocalStorage.saveData();

        // Clear data from memory
        LocalStorage.users.clear();
        LocalStorage.contacts.clear();

        // Reload data from local storage
        LocalStorage.loadData();

        // Verify the saved account
        assertTrue(
            LocalStorage.users.containsKey(username)
        );

        assertEquals(
            "123456",
            LocalStorage.users.get(username)
        );

        // Verify the saved contact
        Contact restored = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        assertNotNull(restored);
        assertEquals("John Smith", restored.name);
        assertEquals("0912345678", restored.phone);
        assertEquals("john@gmail.com", restored.email);
        assertEquals("Friends", restored.groupName);

    } finally {
        // Restore the original application data
        LocalStorage.users = originalUsers;
        LocalStorage.contacts = originalContacts;
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC16: Search contact by phone number
// Limitation: Phone number filtering is implemented in the test itself.
@Test
void TC16_SearchContactByPhoneNumber() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_search_phone_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0987654321",
        "david@gmail.com", "Family", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert sample contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);

        String keyword = "0912345678";

        // Filter contacts by phone number
        java.util.List<Contact> results =
                dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.phone.contains(keyword))
                .collect(
                    java.util.stream.Collectors.toList()
                );

        // Verify the search results
        assertEquals(1, results.size());
        assertEquals("John Smith", results.get(0).name);
        assertEquals("0912345678", results.get(0).phone);

    } finally {
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC17: Search contact with a non-existing keyword
// Limitation: Search logic is implemented in the test itself.
@Test
void TC17_SearchNonExistingContact() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_search_empty_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0987654321",
        "david@gmail.com", "Family", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert sample contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);

        String keyword = "Michael";

        // Retrieve and filter contacts
        java.util.List<Contact> contacts =
                dao.fetchContacts(userId, false);

        assertEquals(2, contacts.size());

        java.util.List<Contact> results =
                contacts.stream()
                .filter(c -> c.name.toLowerCase()
                    .contains(keyword.toLowerCase()))
                .collect(
                    java.util.stream.Collectors.toList()
                );

        // Verify that no matching contact exists
        assertTrue(results.isEmpty());
        assertEquals(0, results.size());

    } finally {
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC18: Login with a non-existing username
@Test
void TC18_NonExistingUsername() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_nonexisting_user_"
            + System.nanoTime();

    String password = "123456";

    // Verify that the username does not exist
    assertFalse(
        LocalStorage.users.containsKey(username)
    );

    // Attempt to log in
    int result = dao.loginAndGetUserId(
        username, password
    );

    // Verify that login is rejected
    assertEquals(-1, result);
}
// TC19: Login with an empty username
@Test
void TC19_EmptyUsername() {
    ContactDAO dao = new ContactDAO();

    String username = "";
    String password = "123456";

    // Attempt to log in with an empty username
    int result = dao.loginAndGetUserId(
        username, password
    );

    // Verify that login is rejected
    assertEquals(
        -1, result,
        "Empty username must be rejected"
    );
}
// TC20: Login with an empty password
@Test
void TC20_EmptyPassword() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_empty_password_user_"
            + System.nanoTime();

    // Create a temporary test account
    LocalStorage.users.put(username, "123456");

    try {
        // Attempt to log in with an empty password
        int result = dao.loginAndGetUserId(
            username, ""
        );

        // Verify that login is rejected
        assertEquals(
            -1, result,
            "Empty password must be rejected"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
    }
} 
// TC21: Register with an empty username
// FAIL: ContactDAO does not validate empty usernames
// before creating new user accounts.

@Test
void TC21_RegisterEmptyUsername() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "";
    String password = "123456";

    boolean existed = LocalStorage.users.containsKey(username);
    String previous = LocalStorage.users.get(username);

    try {
        // Attempt to register with an empty username
        String result = dao.registerUserWithDetail(
            username, password
        );

        // Verify that registration is rejected
        assertNotEquals(
            "OK", result,
            "Empty username must be rejected"
        );

        // Verify that no account is created
        assertFalse(
            LocalStorage.users.containsKey(username)
        );

    } finally {
        // Restore original data
        if (existed) {
            LocalStorage.users.put(username, previous);
        } else {
            LocalStorage.users.remove(username);
        }

        LocalStorage.saveData();
    }
}
// TC22: Register with an empty password
@Test
void TC22_RegisterEmptyPassword() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_register_empty_password_"
            + System.nanoTime();

    String password = "";

    try {
        // Attempt to register with an empty password
        String result = dao.registerUserWithDetail(
            username, password
        );

        // Verify that registration is rejected
        assertNotEquals(
            "OK", result,
            "Empty password must be rejected"
        );

        // Verify that no account is created
        assertFalse(
            LocalStorage.users.containsKey(username)
        );

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC23: Reset password with a non-existing username
@Test
void TC23_ResetNonExistingUsername() {
    ContactDAO dao = new ContactDAO();

    String username = "junit_reset_nonexisting_user_"
            + System.nanoTime();

    String newPassword = "654321";

    // Verify that the account does not exist
    assertFalse(
        LocalStorage.users.containsKey(username)
    );

    // Attempt to reset the password
    boolean result = dao.resetPassword(
        username, newPassword
    );

    // Verify that the password reset is rejected
    assertFalse(
        result,
        "Password reset for a non-existing account must be rejected"
    );

    // Verify that no new account is created
    assertFalse(
        LocalStorage.users.containsKey(username)
    );
}
// TC24: Reset password with an empty password
// FAIL: The resetPassword() method does not validate
// empty passwords before updating user credentials.
@Test
void TC24_ResetEmptyPassword() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_reset_empty_user_"
            + System.nanoTime();

    String oldPassword = "123456";
    String newPassword = "";

    // Create a temporary test account
    LocalStorage.users.put(username, oldPassword);

    try {
        // Attempt to reset to an empty password
        boolean result = dao.resetPassword(
            username, newPassword
        );

        // Verify that the request is rejected
        assertFalse(
            result,
            "Empty new password must be rejected"
        );

        // Verify that the original password is unchanged
        assertEquals(
            oldPassword,
            LocalStorage.users.get(username)
        );

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC25: Reset password with a short password
// FAIL: The resetPassword() method does not validate
// the minimum password length before updating user credentials.
@Test
void TC25_ResetShortPassword() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_reset_short_user_"
            + System.nanoTime();

    String oldPassword = "123456";
    String newPassword = "123";

    // Create a temporary test account
    LocalStorage.users.put(username, oldPassword);

    try {
        // Attempt to reset to a short password
        boolean result = dao.resetPassword(
            username, newPassword
        );

        // Verify that the short password is rejected
        assertFalse(
            result,
            "Passwords with fewer than 4 characters must be rejected"
        );

        // Verify that the original password remains unchanged
        assertEquals(
            oldPassword,
            LocalStorage.users.get(username)
        );

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC26: Add contact with an empty name
// FAIL: ContactDAO does not validate empty contact names
// before saving new contacts.@Test
void TC26_AddContactEmptyName() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_empty_name_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert a contact with an empty name
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Contact with an empty name must not be saved"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC27: Add contact with an empty phone number
// FAIL: ContactDAO does not validate empty phone numbers
// before saving new contacts.
@Test
void TC27_AddContactEmptyPhone() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_empty_phone_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert an invalid contact
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Contact with an empty phone number must not be saved"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC28: Add contact with special characters in name
// FAIL: ContactDAO does not validate special characters
// in contact names before saving new contacts.
@Test
void TC28_AddContactSpecialCharacters() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_special_name_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John@#$",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert a contact with an invalid name
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Contact name containing special characters must be rejected"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC29: Add contact with an invalid email address
// FAIL: ContactDAO does not validate email addresses
// before saving new contacts.
@Test
void TC29_AddContactInvalidEmail() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_invalid_email_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "john123",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert a contact with an invalid email
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Contact with an invalid email must not be saved"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC30: Add contact with an empty email address
@Test
void TC30_AddContactEmptyEmail() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_empty_email_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a contact without an email address
        dao.insert(userId, contact);

        // Retrieve the saved contact
        Contact saved = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        // Verify that the contact is saved successfully
        assertNotNull(saved);
        assertEquals("John Smith", saved.name);
        assertEquals("0912345678", saved.phone);
        assertEquals("", saved.email);
        assertEquals("Friends", saved.groupName);

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC31: Add contact with a short phone number
// FAIL: ContactDAO does not validate the minimum
// phone number length before saving new contacts.
@Test
void TC31_AddContactShortPhone() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_short_phone_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "123456",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert a contact with a short phone number
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Phone numbers with fewer than 7 digits must be rejected"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC32: Add contact with a long phone number
// FAIL: ContactDAO does not validate the maximum
// phone number length before saving new contacts.
@Test
void TC32_AddContactLongPhone() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_long_phone_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "123456789012345678901",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Attempt to insert a contact with a long phone number
        dao.insert(userId, contact);

        // Check whether the invalid contact exists
        boolean exists = dao.fetchContacts(userId, false)
                .stream()
                .anyMatch(c -> c.id == contact.id);

        // Verify that the invalid contact is rejected
        assertFalse(
            exists,
            "Phone numbers exceeding 20 digits must be rejected"
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC33: Add contact with minimum valid phone length
// Boundary Value Analysis: 7 digits
@Test
void TC33_AddContactMinimumPhoneLength() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_min_phone_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "1234567",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a contact with a valid 7-digit phone number
        dao.insert(userId, contact);

        // Retrieve the saved contact
        Contact saved = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        // Verify that the contact is saved correctly
        assertNotNull(saved);
        assertEquals("John Smith", saved.name);
        assertEquals("1234567", saved.phone);
        assertEquals(7, saved.phone.length());

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC34: Add contact with maximum valid phone length
// Boundary Value Analysis: 20 digits
@Test
void TC34_AddContactMaximumPhoneLength() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_max_phone_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "12345678901234567890",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a contact with a valid 20-digit phone number
        dao.insert(userId, contact);

        // Retrieve the saved contact
        Contact saved = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contact.id)
                .findFirst()
                .orElse(null);

        // Verify that the contact is saved correctly
        assertNotNull(saved);
        assertEquals("John Smith", saved.name);
        assertEquals("12345678901234567890", saved.phone);
        assertEquals(20, saved.phone.length());

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC35: Register with minimum valid password length
// Boundary Value Analysis: 4 characters
@Test
void TC35_RegisterMinimumPasswordLength() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_min_password_user_"
            + System.nanoTime();

    String password = "1234";

    try {
        // Register with a 4-character password
        String result = dao.registerUserWithDetail(
            username, password
        );

        // Verify successful registration
        assertEquals("OK", result);

        // Verify that the account exists
        assertTrue(
            LocalStorage.users.containsKey(username)
        );

        // Verify the stored password
        assertEquals(
            password,
            LocalStorage.users.get(username)
        );

        // Verify login with the registered account
        assertTrue(
            dao.loginAndGetUserId(username, password) > 0
        );

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC36: Verify user data isolation
@Test
void TC36_UserDataIsolation() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String userA = "junit_user_A_" + System.nanoTime();
    String userB = "junit_user_B_" + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(userA, "123456");
    LocalStorage.users.put(userB, "123456");

    Contact contactA = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contactB = new Contact(
        0, "David Brown", "0987654321",
        "david@gmail.com", "Family", false, 0
    );

    try {
        int userIdA = dao.loginAndGetUserId(
            userA, "123456"
        );

        int userIdB = dao.loginAndGetUserId(
            userB, "123456"
        );

        assertTrue(userIdA > 0);
        assertTrue(userIdB > 0);
        assertNotEquals(userIdA, userIdB);

        // Insert separate contacts for each user
        dao.insert(userIdA, contactA);
        dao.insert(userIdB, contactB);

        // Retrieve each user's contact list
        java.util.List<Contact> contactsA =
                dao.fetchContacts(userIdA, false);

        java.util.List<Contact> contactsB =
                dao.fetchContacts(userIdB, false);

        // Verify contact ownership
        assertEquals(1, contactsA.size());
        assertEquals(1, contactsB.size());

        assertEquals(contactA.id, contactsA.get(0).id);
        assertEquals(contactB.id, contactsB.get(0).id);

        assertEquals(userIdA, contactsA.get(0).userId);
        assertEquals(userIdB, contactsB.get(0).userId);

        // Verify that contacts are isolated
        assertFalse(
            contactsA.stream()
                .anyMatch(c -> c.id == contactB.id)
        );

        assertFalse(
            contactsB.stream()
                .anyMatch(c -> c.id == contactA.id)
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contactA);
        LocalStorage.contacts.remove(contactB);
        LocalStorage.users.remove(userA);
        LocalStorage.users.remove(userB);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
 // TC37: Verify contact sorting by name
@Test
void TC37_ContactSortingByName() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_sort_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "David Brown", "0912345678",
        "david@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "alice Smith", "0923456789",
        "alice@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, "Brian Wilson", "0934567890",
        "brian@gmail.com", "Work", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert contacts in an unsorted order
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);
        dao.insert(userId, contact3);

        // Retrieve the sorted contact list
        java.util.List<Contact> contacts =
                dao.fetchContacts(userId, false);

        // Verify the number of contacts
        assertEquals(3, contacts.size());

        // Verify alphabetical order
        assertEquals("alice Smith", contacts.get(0).name);
        assertEquals("Brian Wilson", contacts.get(1).name);
        assertEquals("David Brown", contacts.get(2).name);

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.contacts.remove(contact3);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC38: Move multiple contacts to Trash
@Test
void TC38_MoveMultipleContactsToTrash() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_multiple_trash_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0923456789",
        "david@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, "Brian Wilson", "0934567890",
        "brian@gmail.com", "Work", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert three contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);
        dao.insert(userId, contact3);

        assertEquals(
            3, dao.fetchContacts(userId, false).size()
        );

        // Move two contacts to Trash
        dao.updateTrashStatus(contact1.id, true);
        dao.updateTrashStatus(contact2.id, true);

        // Retrieve active and deleted contacts
        java.util.List<Contact> activeContacts =
                dao.fetchContacts(userId, false);

        java.util.List<Contact> trashContacts =
                dao.fetchContacts(userId, true);

        // Verify the number of contacts
        assertEquals(1, activeContacts.size());
        assertEquals(2, trashContacts.size());

        // Verify the remaining active contact
        assertEquals(
            contact3.id, activeContacts.get(0).id
        );

        // Verify deleted contacts
        assertTrue(trashContacts.stream()
                .anyMatch(c -> c.id == contact1.id));

        assertTrue(trashContacts.stream()
                .anyMatch(c -> c.id == contact2.id));

        // Verify deletion status and timestamps
        assertTrue(contact1.isDeleted);
        assertTrue(contact2.isDeleted);
        assertFalse(contact3.isDeleted);

        assertTrue(contact1.deletedAt > 0);
        assertTrue(contact2.deletedAt > 0);

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.contacts.remove(contact3);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC39: Restore multiple contacts from Trash
@Test
void TC39_RestoreMultipleContactsFromTrash() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_multiple_restore_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0923456789",
        "david@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, "Brian Wilson", "0934567890",
        "brian@gmail.com", "Work", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert three contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);
        dao.insert(userId, contact3);

        // Move all contacts to Trash
        dao.updateTrashStatus(contact1.id, true);
        dao.updateTrashStatus(contact2.id, true);
        dao.updateTrashStatus(contact3.id, true);

        // Verify initial Trash status
        assertEquals(
            3, dao.fetchContacts(userId, true).size()
        );

        assertEquals(
            0, dao.fetchContacts(userId, false).size()
        );

        // Restore two contacts
        dao.updateTrashStatus(contact1.id, false);
        dao.updateTrashStatus(contact2.id, false);

        // Retrieve active and deleted contacts
        java.util.List<Contact> activeContacts =
                dao.fetchContacts(userId, false);

        java.util.List<Contact> trashContacts =
                dao.fetchContacts(userId, true);

        // Verify the number of contacts
        assertEquals(2, activeContacts.size());
        assertEquals(1, trashContacts.size());

        // Verify restored contacts
        assertTrue(activeContacts.stream()
                .anyMatch(c -> c.id == contact1.id));

        assertTrue(activeContacts.stream()
                .anyMatch(c -> c.id == contact2.id));

        // Verify the remaining deleted contact
        assertEquals(
            contact3.id, trashContacts.get(0).id
        );

        // Verify deletion status
        assertFalse(contact1.isDeleted);
        assertFalse(contact2.isDeleted);
        assertTrue(contact3.isDeleted);

        // Verify deletion timestamps
        assertEquals(0L, contact1.deletedAt);
        assertEquals(0L, contact2.deletedAt);
        assertTrue(contact3.deletedAt > 0);

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.contacts.remove(contact3);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC40: Verify empty contact list for a new user
@Test
void TC40_VerifyEmptyContactList() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_empty_list_user_"
            + System.nanoTime();

    String password = "123456";

    try {
        // Register a new user account
        String result = dao.registerUserWithDetail(
            username, password
        );

        assertEquals("OK", result);

        // Log in to obtain the user ID
        int userId = dao.loginAndGetUserId(
            username, password
        );

        assertTrue(userId > 0);

        // Retrieve active contacts and Trash contacts
        java.util.List<Contact> activeContacts =
                dao.fetchContacts(userId, false);

        java.util.List<Contact> trashContacts =
                dao.fetchContacts(userId, true);

        // Verify that both lists are not null
        assertNotNull(activeContacts);
        assertNotNull(trashContacts);

        // Verify that both lists are empty
        assertTrue(
            activeContacts.isEmpty(),
            "A new user must have an empty contact list"
        );

        assertTrue(
            trashContacts.isEmpty(),
            "A new user must have an empty Trash list"
        );

        assertEquals(0, activeContacts.size());
        assertEquals(0, trashContacts.size());

    } finally {
        // Remove temporary test data
        LocalStorage.users.remove(username);
        LocalStorage.saveData();
    }
}
// TC41: Verify unique contact IDs
@Test
void TC41_VerifyUniqueContactIDs() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_unique_id_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0923456789",
        "david@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, "Brian Wilson", "0934567890",
        "brian@gmail.com", "Work", false, 0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert three contacts
        dao.insert(userId, contact1);
        dao.insert(userId, contact2);
        dao.insert(userId, contact3);

        // Verify that all contact IDs are positive
        assertTrue(contact1.id > 0);
        assertTrue(contact2.id > 0);
        assertTrue(contact3.id > 0);

        // Verify that contact IDs are unique
        assertNotEquals(contact1.id, contact2.id);
        assertNotEquals(contact1.id, contact3.id);
        assertNotEquals(contact2.id, contact3.id);

        // Verify that all contacts are saved
        java.util.List<Contact> contacts =
                dao.fetchContacts(userId, false);

        assertEquals(3, contacts.size());

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact1);
        LocalStorage.contacts.remove(contact2);
        LocalStorage.contacts.remove(contact3);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC42: Verify contact initials
@Test
void TC42_VerifyContactInitials() {

    Contact contact1 = new Contact(
        0, "John Smith", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "David Brown", "0923456789",
        "david@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, "alice", "0934567890",
        "alice@gmail.com", "Work", false, 0
    );

    // Verify initials for two-word names
    assertEquals("JS", contact1.getInitials());
    assertEquals("DB", contact2.getInitials());

    // Verify initials for a single-word lowercase name
    assertEquals("AL", contact3.getInitials());
}
// TC43: Verify contact initials with empty names
@Test
void TC43_VerifyContactInitialsEmptyName() {

    Contact contact1 = new Contact(
        0, "", "0912345678",
        "john@gmail.com", "Friends", false, 0
    );

    Contact contact2 = new Contact(
        0, "   ", "0923456789",
        "david@gmail.com", "Family", false, 0
    );

    Contact contact3 = new Contact(
        0, null, "0934567890",
        "brian@gmail.com", "Work", false, 0
    );

    // Verify initials for an empty name
    assertEquals("??", contact1.getInitials());

    // Verify initials for a whitespace-only name
    assertEquals("??", contact2.getInitials());

    // Verify initials for a null name
    assertEquals("??", contact3.getInitials());
}
// TC44: Update Trash status of a non-existent contact
@Test
void TC44_UpdateNonExistentContactTrashStatus() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_invalid_contact_id_user_"
            + System.nanoTime();

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert a valid contact
        dao.insert(userId, contact);

        // Verify initial contact status
        assertEquals(
            1, dao.fetchContacts(userId, false).size()
        );

        assertEquals(
            0, dao.fetchContacts(userId, true).size()
        );

        // Attempt to delete a non-existent contact
        assertDoesNotThrow(() ->
            dao.updateTrashStatus(-1, true)
        );

        // Verify that the existing contact is unchanged
        assertFalse(contact.isDeleted);
        assertEquals(0L, contact.deletedAt);

        // Verify active contact list
        assertEquals(
            1, dao.fetchContacts(userId, false).size()
        );

        // Verify that Trash remains empty
        assertEquals(
            0, dao.fetchContacts(userId, true).size()
        );

        assertEquals(
            contact.id,
            dao.fetchContacts(userId, false).get(0).id
        );

    } finally {
        // Remove temporary test data
        LocalStorage.contacts.remove(contact);
        LocalStorage.users.remove(username);
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}
// TC45: Verify contact data persistence after update
@Test
void TC45_VerifyContactPersistenceAfterUpdate() {
    LocalStorage.loadData();

    ContactDAO dao = new ContactDAO();

    String username = "junit_update_persistence_user_"
            + System.nanoTime();

    // Back up existing data
    java.util.Map<String, String> oldUsers =
            new java.util.LinkedHashMap<>(LocalStorage.users);

    java.util.List<Contact> oldContacts =
            new java.util.ArrayList<>(LocalStorage.contacts);

    int oldNextId = LocalStorage.nextContactId;

    LocalStorage.users.put(username, "123456");

    Contact contact = new Contact(
        0,
        "John Smith",
        "0912345678",
        "john@gmail.com",
        "Friends",
        false,
        0
    );

    try {
        int userId = dao.loginAndGetUserId(
            username, "123456"
        );

        assertTrue(userId > 0);

        // Insert the original contact
        dao.insert(userId, contact);

        int contactId = contact.id;

        // Update contact information
        contact.name = "John Wilson";
        contact.phone = "0987654321";
        contact.email = "wilson@gmail.com";
        contact.groupName = "Work";

        dao.update(contact);

        // Clear in-memory data
        LocalStorage.users.clear();
        LocalStorage.contacts.clear();
        LocalStorage.nextContactId = 1;

        // Reload saved data from local storage
        LocalStorage.loadData();

        // Retrieve the updated contact
        Contact saved = dao.fetchContacts(userId, false)
                .stream()
                .filter(c -> c.id == contactId)
                .findFirst()
                .orElse(null);

        // Verify updated contact information
        assertNotNull(saved);

        assertEquals(contactId, saved.id);
        assertEquals("John Wilson", saved.name);
        assertEquals("0987654321", saved.phone);
        assertEquals("wilson@gmail.com", saved.email);
        assertEquals("Work", saved.groupName);

        assertFalse(saved.isDeleted);

    } finally {
        // Restore original data
        LocalStorage.users = oldUsers;
        LocalStorage.contacts = oldContacts;
        LocalStorage.nextContactId = oldNextId;
        LocalStorage.saveData();
    }
}

}
