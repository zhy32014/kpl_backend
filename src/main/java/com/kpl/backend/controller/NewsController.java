package com.kpl.backend.controller;

import com.kpl.backend.dto.ApiResponse;
import com.kpl.backend.entity.News;
import com.kpl.backend.service.InMemoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Autowired
    private InMemoryStorageService storageService;

    // GET /api/news?page=0&size=10
    @GetMapping
    public ResponseEntity<ApiResponse<List<News>>> getNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<News> news = storageService.getAllNews().stream()
                .filter(n -> "published".equals(n.getStatus()))
                .sorted((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()))
                .skip(page * size)
                .limit(size)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(news));
    }

    // GET /api/news/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<News>> getNewsDetail(@PathVariable Integer id) {
        return storageService.getNewsById(id).map(news -> {
            news.setViews(news.getViews() + 1);
            storageService.saveNews(news);
            return ResponseEntity.ok(ApiResponse.success(news));
        }).orElse(ResponseEntity.notFound().build());
    }

    // GET /api/news/featured — 头条新闻
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<News>>> getFeatured() {
        List<News> featuredNews = storageService.getAllNews().stream()
                .filter(n -> n.getIsFeatured() && "published".equals(n.getStatus()))
                .sorted((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(featuredNews));
    }

    // GET /api/news/category/{category}
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<News>>> getByCategory(@PathVariable String category) {
        List<News> categoryNews = storageService.getAllNews().stream()
                .filter(n -> category.equals(n.getCategory()) && "published".equals(n.getStatus()))
                .sorted((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(categoryNews));
    }

    // GET /api/news/search?q=关键词
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<News>>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<News> searchResults = storageService.getAllNews().stream()
                .filter(n -> (n.getTitle().contains(q) || n.getContent().contains(q)) && "published".equals(n.getStatus()))
                .sorted((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()))
                .skip(page * size)
                .limit(size)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(searchResults));
    }

    // POST /api/news — 管理员发布
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<News>> createNews(@RequestBody News news) {
        return ResponseEntity.ok(ApiResponse.success("发布成功", storageService.saveNews(news)));
    }

    // PUT /api/news/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<News>> updateNews(@PathVariable Integer id, @RequestBody News updated) {
        updated.setId(id);
        return ResponseEntity.ok(ApiResponse.success("更新成功", storageService.saveNews(updated)));
    }

    // DELETE /api/news/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteNews(@PathVariable Integer id) {
        storageService.deleteNews(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
