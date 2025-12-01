package com.example.dz02sam;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class MessageController {
    private final List<String> messages = new ArrayList<>();


    // curl -X POST http://localhost:8080/api/messages -H "Content-Type: text/plain" -d "Hello World"
    @PostMapping("messages")
    public ResponseEntity<Void> addMessage(@RequestBody String text) {
        messages.add(text);
        return ResponseEntity.accepted().build();
    }

    // curl -X GET http://localhost:8080/api/messages/0
    @GetMapping("messages/{index}")
    public ResponseEntity<String> getMessage(@PathVariable("index") Integer index) {
        return ResponseEntity.ok(messages.get(index));
    }

    // curl -X DELETE http://localhost:8080/api/messages/0
    @DeleteMapping("messages/{index}")
    public ResponseEntity<Void> deleteText(@PathVariable("index") Integer index) {
        messages.remove((int) index);
        return ResponseEntity.noContent().build();
    }

    // curl -X PUT http://localhost:8080/api/messages/0 -H "Content-Type: text/plain" -d "Updated message"
    @PutMapping("messages/{index}")
    public ResponseEntity<Void> updateMessage(
            @PathVariable("index") Integer i,
            @RequestBody String message) {
        messages.remove((int) i);
        messages.add(i, message);
        return ResponseEntity.accepted().build();
    }
    // curl -X GET http://localhost:8080/api/messages/search/hello
    @GetMapping("messages/search/{text}")
    public ResponseEntity<Integer> searchMessage(@PathVariable("text") String text) {
        for (int i = 0; i < messages.size(); i++) {
            if (messages.get(i).contains(text)) {
                return ResponseEntity.ok(i);
            }
        }
        return ResponseEntity.notFound().build();
    }
    // curl -X GET http://localhost:8080/api/messages/count
    @GetMapping("messages/count")
    public ResponseEntity<Integer> getMessagesCount() {
        return ResponseEntity.ok(messages.size());
    }
    // curl -X POST http://localhost:8080/api/messages/1/create -H "Content-Type: text/plain" -d "New message at index 1"
    @PostMapping("messages/{index}/create")
    public ResponseEntity<Void> createMessageAtIndex(
            @PathVariable("index") Integer index,
            @RequestBody String text) {
        if (index >= 0 && index <= messages.size()) {
            messages.add(index, text);
            return ResponseEntity.accepted().build();
        }
        return ResponseEntity.badRequest().build();
    }
    // curl -X DELETE http://localhost:8080/api/messages/search/hello
    @DeleteMapping("messages/search/{text}")
    public ResponseEntity<Void> deleteMessagesByText(@PathVariable("text") String text) {
        messages.removeIf(message -> message.contains(text));
        return ResponseEntity.noContent().build();
    }
    // curl -X GET "http://localhost:8080/api/messages?startsWith=hello"
    @GetMapping("messages")
    public ResponseEntity<List<String>> getMessages(
            @RequestParam(value = "startsWith", required = false) String startsWith) {
        if (startsWith != null && !startsWith.isEmpty()) {
            List<String> filteredMessages = messages.stream()
                    .filter(msg -> msg.startsWith(startsWith))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(filteredMessages);
        }
        return ResponseEntity.ok(messages);
    }
}
