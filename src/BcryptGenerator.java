import org.mindrot.jbcrypt.BCrypt;

public class BcryptGenerator {

    public static void main(String[] args) {
        // If you pass a password as an argument, use that.
        // Otherwise default to "password123"
        String password = args.length > 0 ? args[0] : "password123";

        // 12 is a good default work factor (cost)
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt(12));

        System.out.println("Plain password : " + password);
        System.out.println("BCrypt hash    : " + hashed);
    }
}
