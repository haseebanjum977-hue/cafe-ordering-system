/** A login account. role is "Customer" or "Staff". */
public class User {
    String username;
    String password;
    String role;

    User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    boolean isStaff() {
        return role.equals("Staff");
    }
}
