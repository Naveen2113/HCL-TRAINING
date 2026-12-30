/*
 * ISOLATED EDUCATIONAL EXAMPLE — DO NOT COPY INTO PRODUCTION CODE.
 * Excluded from Maven compilation via <exclude>day-39-ai-integration-security/**</exclude>.
 */
package securityflawhunt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class Example3IdorAndPrivilegeEscalation {

    // FLAW 1 & FLAW 2: Mass assignment (role from request body) + plain-text password
    @PostMapping("/insecure/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        String role = (String) body.getOrDefault("role", "USER");
        // FLAW 5: Returns password in API response
        return Map.of("username", username, "password", password, "role", role);
    }

    // FLAW 3 (IDOR): Missing ownership check — any user can access another user's borrow record
    @GetMapping("/insecure/borrows/{id}")
    public Map<String, Object> getBorrowRecord(@PathVariable Long id) {
        return Map.of("borrowId", id, "borrowerName", "Another User", "status", "BORROWED");
    }

    // FLAW 4: Missing @PreAuthorize("hasRole('ADMIN')") on destructive admin endpoint
    @DeleteMapping("/insecure/admin/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        return "Deleted user " + id;
    }

    @GetMapping("/insecure/admin/users")
    public List<Map<String, String>> listAllUsersWithSecrets() {
        return List.of(Map.of("username", "admin", "password", "plaintext-secret"));
    }
}
