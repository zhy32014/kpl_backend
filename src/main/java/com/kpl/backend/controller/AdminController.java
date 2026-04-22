package com.kpl.backend.controller;

import com.kpl.backend.dto.ApiResponse;
import com.kpl.backend.entity.*;
import com.kpl.backend.service.InMemoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理后台控制器 — 所有接口需要 ADMIN 角色
 */
@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private InMemoryStorageService storageService;

    // ====== 仪表盘统计 ======
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", storageService.getAllUsers().size());
        stats.put("totalTeams", storageService.getAllTeams().size());
        stats.put("totalMatches", storageService.getAllMatches().size());
        stats.put("totalNews", storageService.getAllNews().size());
        stats.put("totalPosts", storageService.getAllPosts().size());
        stats.put("ongoingMatches", storageService.getAllMatches().stream().filter(m -> "ongoing".equals(m.getStatus())).count());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ====== 用户管理 ======
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<User> users = storageService.getAllUsers().stream()
                .skip(page * size)
                .limit(size)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<String>> updateRole(
            @PathVariable Integer id, @RequestParam String role) {
        storageService.getAllUsers().stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .ifPresent(user -> {
                    user.setRole(role);
                    storageService.saveUser(user);
                });
        return ResponseEntity.ok(ApiResponse.success("角色已更新", null));
    }

    @PutMapping("/users/{id}/enabled")
    public ResponseEntity<ApiResponse<String>> toggleEnabled(
            @PathVariable Integer id, @RequestParam Boolean enabled) {
        storageService.getAllUsers().stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .ifPresent(user -> {
                    user.setEnabled(enabled);
                    storageService.saveUser(user);
                });
        return ResponseEntity.ok(ApiResponse.success(enabled ? "账号已启用" : "账号已禁用", null));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id) {
        storageService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    // ====== 比赛管理：直接修改比分/状态 ======
    @PatchMapping("/matches/{id}/score")
    public ResponseEntity<ApiResponse<MatchRecord>> updateScore(
            @PathVariable String id,
            @RequestParam Integer scoreA,
            @RequestParam Integer scoreB,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String result) {
        return storageService.getMatchById(id).map(match -> {
            match.setTeamAScore(scoreA);
            match.setTeamBScore(scoreB);
            if (status != null) match.setStatus(status);
            if (result != null) match.setResult(result);
            return ResponseEntity.ok(ApiResponse.success("比分已更新", storageService.saveMatch(match)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/matches/{id}/replay")
    public ResponseEntity<ApiResponse<MatchRecord>> updateReplay(
            @PathVariable String id,
            @RequestParam String replayUrl) {
        return storageService.getMatchById(id).map(match -> {
            match.setReplayUrl(replayUrl);
            return ResponseEntity.ok(ApiResponse.success("回放链接已更新", storageService.saveMatch(match)));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ====== 内容审核：帖子管理 ======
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

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable Integer id) {
        storageService.deletePost(id);
        return ResponseEntity.ok(ApiResponse.success("帖子已删除", null));
    }
}
