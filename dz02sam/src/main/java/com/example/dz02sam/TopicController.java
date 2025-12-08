package com.example.dz02sam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class TopicController {
    private final Map<Long, Topic> topics = new HashMap<>();
    private final Map<Long, Comment> comments = new HashMap<>();
    private final AtomicLong topicIdGenerator = new AtomicLong(1);
    private final AtomicLong commentIdGenerator = new AtomicLong(1);

    //curl -X POST http://localhost:8080/api/topics -H "Content-Type: application/json" -d "{\"title\":\"Новая тема\",\"content\":\"Содержание темы\"}"
    @PostMapping("/topics")
    public ResponseEntity<Topic> createTopic(@RequestBody Topic topic) {
        if (topic.getTitle() == null || topic.getTitle().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Long id = topicIdGenerator.getAndIncrement();
        topic.setId(id);
        topic.setCreatedAt(LocalDateTime.now());
        topic.setUpdatedAt(LocalDateTime.now());
        topics.put(id, topic);

        return ResponseEntity.ok(topic);
    }

    // curl -X DELETE http://localhost:8080/api/topics/1
    @DeleteMapping("/topics/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
        if (!topics.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        topics.remove(id);
        comments.values().removeIf(comment -> comment.getTopicId().equals(id));
        return ResponseEntity.noContent().build();
    }

    // curl -X GET "http://localhost:8080/api/topics?sortBy=createdAt&direction=DESC"
    @GetMapping("/topics")
    public ResponseEntity<List<Topic>> getTopics(
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        List<Topic> topicList = new ArrayList<>(topics.values());

        Comparator<Topic> comparator = switch (sortBy.toLowerCase()) {
            case "title" -> Comparator.comparing(Topic::getTitle);
            case "updatedat" -> Comparator.comparing(Topic::getUpdatedAt);
            default -> Comparator.comparing(Topic::getCreatedAt);
        };

        if ("ASC".equalsIgnoreCase(direction)) {
            topicList.sort(comparator);
        } else {
            topicList.sort(comparator.reversed());
        }

        return ResponseEntity.ok(topicList);
    }

    //curl -X PUT http://localhost:8080/api/topics/1 -H "Content-Type: application/json" -d "{\"title\":\"Обновленный заголовок\",\"content\":\"Обновленное содержание\"}"
    @PutMapping("/topics/{id}")
    public ResponseEntity<Topic> updateTopic(@PathVariable Long id, @RequestBody Topic updatedTopic) {
        Topic topic = topics.get(id);
        if (topic == null) {
            return ResponseEntity.notFound().build();
        }

        if (updatedTopic.getTitle() != null) {
            topic.setTitle(updatedTopic.getTitle());
        }
        if (updatedTopic.getContent() != null) {
            topic.setContent(updatedTopic.getContent());
        }

        return ResponseEntity.ok(topic);
    }

    // curl -X GET http://localhost:8080/api/topics/count
    @GetMapping("/topics/count")
    public ResponseEntity<Long> getTopicsCount() {
        return ResponseEntity.ok((long) topics.size());
    }

    // curl -X DELETE http://localhost:8080/api/topics
    @DeleteMapping("/topics")
    public ResponseEntity<Void> deleteAllTopics() {
        topics.clear();
        comments.clear();
        return ResponseEntity.noContent().build();
    }

    // curl -X GET http://localhost:8080/api/topics/1
    @GetMapping("/topics/{id}")
    public ResponseEntity<Topic> getTopic(@PathVariable Long id) {
        Topic topic = topics.get(id);
        if (topic == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(topic);
    }

    // curl -X POST http://localhost:8080/api/topics/1/comments -H "Content-Type: application/json" -d "{\"username\":\"ivanov\",\"content\":\"Мой комментарий\"}"
    @PostMapping("/topics/{topicId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long topicId,
            @RequestBody Comment comment) {

        if (!topics.containsKey(topicId)) {
            return ResponseEntity.notFound().build();
        }

        if (comment.getUsername() == null || comment.getContent() == null) {
            return ResponseEntity.badRequest().build();
        }

        Long id = commentIdGenerator.getAndIncrement();
        comment.setId(id);
        comment.setTopicId(topicId);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        comments.put(id, comment);

        return ResponseEntity.ok(comment);
    }

    // curl -X DELETE http://localhost:8080/api/topics/1/comments/1
    @DeleteMapping("/topics/{topicId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long topicId,
            @PathVariable Long commentId) {

        Comment comment = comments.get(commentId);
        if (comment == null || !comment.getTopicId().equals(topicId)) {
            return ResponseEntity.notFound().build();
        }

        comments.remove(commentId);
        return ResponseEntity.noContent().build();
    }

    // curl -X PUT http://localhost:8080/api/topics/1/comments/1 -H "Content-Type: application/json" -d "{\"content\":\"Обновленный комментарий\"}"
    @PutMapping("/topics/{topicId}/comments/{commentId}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable Long topicId,
            @PathVariable Long commentId,
            @RequestBody Comment updatedComment) {

        Comment comment = comments.get(commentId);
        if (comment == null || !comment.getTopicId().equals(topicId)) {
            return ResponseEntity.notFound().build();
        }

        if (updatedComment.getContent() != null) {
            comment.setContent(updatedComment.getContent());
        }

        return ResponseEntity.ok(comment);
    }

    // curl -X GET "http://localhost:8080/api/topics/1/comments?sortBy=createdAt&direction=ASC"
    @GetMapping("/topics/{topicId}/comments")
    public ResponseEntity<List<Comment>> getTopicComments(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        if (!topics.containsKey(topicId)) {
            return ResponseEntity.notFound().build();
        }

        List<Comment> commentList = comments.values().stream()
                .filter(comment -> comment.getTopicId().equals(topicId))
                .collect(Collectors.toList());

        Comparator<Comment> comparator = switch (sortBy.toLowerCase()) {
            case "username" -> Comparator.comparing(Comment::getUsername);
            case "updatedat" -> Comparator.comparing(Comment::getUpdatedAt);
            default -> Comparator.comparing(Comment::getCreatedAt);
        };

        if ("DESC".equalsIgnoreCase(direction)) {
            commentList.sort(comparator.reversed());
        } else {
            commentList.sort(comparator);
        }

        return ResponseEntity.ok(commentList);
    }

    // curl -X GET "http://localhost:8080/api/comments?username=ivanov&sortBy=createdAt&direction=DESC"
    @GetMapping("/comments")
    public ResponseEntity<List<Comment>> getUserComments(
            @RequestParam String username,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        List<Comment> commentList = comments.values().stream()
                .filter(comment -> comment.getUsername().equals(username))
                .collect(Collectors.toList());

        Comparator<Comment> comparator = switch (sortBy.toLowerCase()) {
            case "topicid" -> Comparator.comparing(Comment::getTopicId);
            case "updatedat" -> Comparator.comparing(Comment::getUpdatedAt);
            default -> Comparator.comparing(Comment::getCreatedAt);
        };

        if ("DESC".equalsIgnoreCase(direction)) {
            commentList.sort(comparator.reversed());
        } else {
            commentList.sort(comparator);
        }

        return ResponseEntity.ok(commentList);
    }

    //curl -X PUT http://localhost:8080/api/topics/1/comments/1 -H "Content-Type: application/json" -d "{\"username\":\"ivanov\",\"content\":\"Новый текст комментария\"}"
    @PutMapping("/topics/{topicId}/comments/{commentId}/user/{username}")
    public ResponseEntity<Comment> updateUserComment(
            @PathVariable Long topicId,
            @PathVariable Long commentId,
            @PathVariable String username,
            @RequestBody Comment updatedComment) {

        Comment comment = comments.get(commentId);
        if (comment == null ||
                !comment.getTopicId().equals(topicId) ||
                !comment.getUsername().equals(username)) {
            return ResponseEntity.notFound().build();
        }

        if (updatedComment.getContent() != null) {
            comment.setContent(updatedComment.getContent());
        }

        return ResponseEntity.ok(comment);
    }

    // curl -X DELETE http://localhost:8080/api/comments?username=ivanov
    @DeleteMapping("/comments")
    public ResponseEntity<Void> deleteUserComments(@RequestParam String username) {
        comments.values().removeIf(comment -> comment.getUsername().equals(username));
        return ResponseEntity.noContent().build();
    }
}
