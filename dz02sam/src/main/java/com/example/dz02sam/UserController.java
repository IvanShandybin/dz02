package com.example.dz02sam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final List<User> users = new ArrayList<>();

    // curl -X POST http://localhost:8080/api/users -H "Content-Type: application/json" -d "{\"name\":\"John\",\"age\":25}"
    @PostMapping
    public ResponseEntity<Void> addUser(@RequestBody User user) {
        users.add(user);
        return ResponseEntity.accepted().build();
    }

    // curl -X DELETE http://localhost:8080/api/users/0
    @DeleteMapping("/{index}")
    public ResponseEntity<Void> deleteUser(@PathVariable("index") Integer index) {
        if (index >= 0 && index < users.size()) {
            users.remove((int) index);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // curl -X GET http://localhost:8080/api/users/0
    @GetMapping("/{index}")
    public ResponseEntity<User> getUser(@PathVariable("index") Integer index) {
        if (index >= 0 && index < users.size()) {
            return ResponseEntity.ok(users.get(index));
        }
        return ResponseEntity.notFound().build();
    }

    // curl -X GET http://localhost:8080/api/users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(users);
    }

    // curl -X PUT http://localhost:8080/api/users/0/age -H "Content-Type: application/json" -d "30"
    @PutMapping("/{index}/age")
    public ResponseEntity<Void> updateUserAge(
            @PathVariable("index") Integer index,
            @RequestBody Integer newAge) {
        if (index >= 0 && index < users.size()) {
            User user = users.get(index);
            user.setAge(newAge);
            return ResponseEntity.accepted().build();
        }
        return ResponseEntity.notFound().build();
    }
}