
package auth_service.service;

import auth_service.entity.AppUser;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class MapService {

    // FR4: Fast in-memory lookup by username.
    private final Map<String, AppUser> usersByUsername = new HashMap<>();

    public void addUser(AppUser user) {
        if (user == null || user.getUsername() == null
                || user.getUsername().isBlank()) {
            throw new IllegalArgumentException(
                    "User and username must not be null or blank");
        }

        usersByUsername.put(user.getUsername(), user);
    }

    public AppUser findByUsername(String username) {
        return usersByUsername.get(username);
    }

    // FR5: Return a report sorted alphabetically by username.
    public Map<String, String> getSortedUserReport() {
        return usersByUsername.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> "active=" + entry.getValue().isActive(),
                        (existing, replacement) -> replacement,
                        TreeMap::new
                ));
    }

    // FR6: Count active and inactive users.
    public Map<String, Integer> getStatusCounts() {
        return usersByUsername.values()
                .stream()
                .collect(Collectors.groupingBy(
                        user -> user.isActive() ? "Active" : "Inactive",
                        TreeMap::new,
                        Collectors.summingInt(user -> 1)
                ));
    }

    // Sort users by username, then email.
    public List<AppUser> getUsersSortedByUsernameThenEmail() {
        List<AppUser> users = usersByUsername.values()
                .stream()
                .sorted(
                        Comparator.comparing(AppUser::getUsername)
                                .thenComparing(
                                        AppUser::getEmail,
                                        Comparator.nullsLast(
                                                Comparator.naturalOrder())
                                )
                )
                .collect(Collectors.toList());

        return List.copyOf(users);
    }

    public int size() {
        return usersByUsername.size();
    }
}
