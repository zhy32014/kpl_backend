package com.kpl.backend.controller;

import com.kpl.backend.dto.ApiResponse;
import com.kpl.backend.entity.*;
import com.kpl.backend.service.InMemoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/community")
public class CommunityController {

    @Autowired
    private InMemoryStorageService storageService;

    // GET /api/community/posts?page=0&size=20
    @GetMapping("/posts")
    public ResponseEntity<ApiResponse<List<Post>>> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<Post> posts = storageService.getAllPosts().stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .skip(page * size)
                .limit(size)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(posts));
    }

    // POST /api/community/posts — 发帖（需登录）
    @PostMapping("/posts")
    public ResponseEntity<ApiResponse<Post>> createPost(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = storageService.getAllUsers().stream()
                .filter(u -> u.getUsername().equals(userDetails.getUsername()))
                .findFirst()
                .orElseThrow();
        Post post = new Post();
        post.setUser(user);
        post.setContent(body.get("content"));
        post.setTopic(body.get("topic"));
        return ResponseEntity.ok(ApiResponse.success("发布成功", storageService.savePost(post)));
    }

    // GET /api/community/posts/{id}/comments
    @GetMapping("/posts/{id}/comments")
    public ResponseEntity<ApiResponse<List<Comment>>> getComments(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(storageService.getCommentsByPostId(id)));
    }

    // POST /api/community/posts/{id}/comments — 评论（需登录）
    @PostMapping("/posts/{id}/comments")
    public ResponseEntity<ApiResponse<Comment>> addComment(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = storageService.getAllUsers().stream()
                .filter(u -> u.getUsername().equals(userDetails.getUsername()))
                .findFirst()
                .orElseThrow();
        Post post = storageService.getPostById(id).orElseThrow();

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(body.get("content"));
        storageService.saveComment(comment);

        post.setComments(post.getComments() + 1);
        storageService.savePost(post);

        return ResponseEntity.ok(ApiResponse.success("评论成功", comment));
    }

    // POST /api/community/posts/{id}/like — 点赞（需登录）
    @PostMapping("/posts/{id}/like")
    public ResponseEntity<ApiResponse<Void>> likePost(@PathVariable Integer id) {
        Post post = storageService.getPostById(id).orElseThrow();
        post.setLikes(post.getLikes() + 1);
        storageService.savePost(post);
        return ResponseEntity.ok(ApiResponse.success("点赞成功", null));
    }

    // DELETE /api/community/posts/{id} — 删除帖子（本人或管理员）
    @DeleteMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Post post = storageService.getPostById(id).orElseThrow();
        User user = storageService.getAllUsers().stream()
                .filter(u -> u.getUsername().equals(userDetails.getUsername()))
                .findFirst()
                .orElseThrow();
        if (!post.getUser().getId().equals(user.getId()) && !user.getRole().equals("ADMIN")) {
            return ResponseEntity.status(403).body(ApiResponse.error("无权限删除"));
        }
        storageService.deletePost(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
