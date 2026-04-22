package com.kpl.backend.service;

import com.kpl.backend.entity.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class InMemoryStorageService {

    private final Map<Integer, Team> teams = new ConcurrentHashMap<>();
    private final Map<Integer, Player> players = new ConcurrentHashMap<>();
    private final Map<String, MatchRecord> matches = new ConcurrentHashMap<>();
    private final Map<Integer, News> news = new ConcurrentHashMap<>();
    private final Map<Integer, Post> posts = new ConcurrentHashMap<>();
    private final Map<Integer, Comment> comments = new ConcurrentHashMap<>();
    private final Map<Integer, User> users = new ConcurrentHashMap<>();

    private int teamIdCounter = 1;
    private int playerIdCounter = 1;
    private int newsIdCounter = 1;
    private int postIdCounter = 1;
    private int commentIdCounter = 1;
    private int userIdCounter = 1;

    // Team methods
    public List<Team> getAllTeams() {
        return new ArrayList<>(teams.values());
    }

    public List<Team> getTeamsByOrderBySpringRankAsc() {
        return teams.values().stream()
                .sorted(Comparator.comparing(Team::getSpringRank, Comparator.nullsLast(Integer::compare)))
                .collect(Collectors.toList());
    }

    public Optional<Team> getTeamById(Integer id) {
        return Optional.ofNullable(teams.get(id));
    }

    public Team saveTeam(Team team) {
        if (team.getId() == null) {
            team.setId(teamIdCounter++);
            team.setCreatedAt(LocalDateTime.now());
        }
        team.setUpdatedAt(LocalDateTime.now());
        teams.put(team.getId(), team);
        return team;
    }

    public void deleteTeam(Integer id) {
        teams.remove(id);
    }

    public List<Team> searchTeamsByKeyword(String keyword) {
        return teams.values().stream()
                .filter(team -> team.getName().contains(keyword) || 
                        (team.getFullName() != null && team.getFullName().contains(keyword)) ||
                        (team.getShortName() != null && team.getShortName().contains(keyword)))
                .collect(Collectors.toList());
    }

    public List<Team> getChampionTeams() {
        return teams.values().stream()
                .filter(Team::getIsChampion)
                .collect(Collectors.toList());
    }

    public List<Team> getTop6Teams() {
        return teams.values().stream()
                .sorted(Comparator.comparing(Team::getSpringRank, Comparator.nullsLast(Integer::compare)))
                .limit(6)
                .collect(Collectors.toList());
    }

    // Player methods
    public List<Player> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    public List<Player> getPlayersByTeamId(Integer teamId) {
        return players.values().stream()
                .filter(player -> player.getTeam() != null && player.getTeam().getId().equals(teamId))
                .collect(Collectors.toList());
    }

    public Optional<Player> getPlayerById(Integer id) {
        return Optional.ofNullable(players.get(id));
    }

    public Player savePlayer(Player player) {
        if (player.getId() == null) {
            player.setId(playerIdCounter++);
        }
        players.put(player.getId(), player);
        return player;
    }

    public void deletePlayer(Integer id) {
        players.remove(id);
    }

    // Match methods
    public List<MatchRecord> getAllMatches() {
        return new ArrayList<>(matches.values());
    }

    public Optional<MatchRecord> getMatchById(String id) {
        return Optional.ofNullable(matches.get(id));
    }

    public List<MatchRecord> getMatchesByStatus(String status) {
        return matches.values().stream()
                .filter(match -> match.getStatus().equals(status))
                .sorted(Comparator.comparing(MatchRecord::getMatchDate).reversed())
                .collect(Collectors.toList());
    }

    public List<MatchRecord> getMatchesByTeamId(String teamId) {
        return matches.values().stream()
                .filter(match -> match.getTeamAId().equals(teamId) || match.getTeamBId().equals(teamId))
                .collect(Collectors.toList());
    }

    public List<MatchRecord> getRecentMatches(int size) {
        return matches.values().stream()
                .sorted(Comparator.comparing(MatchRecord::getMatchDate).reversed())
                .limit(size)
                .collect(Collectors.toList());
    }

    public List<MatchRecord> getFinals() {
        return matches.values().stream()
                .filter(match -> match.getStage() != null && match.getStage().contains("总决赛"))
                .sorted(Comparator.comparing(MatchRecord::getMatchDate).reversed())
                .collect(Collectors.toList());
    }

    public MatchRecord saveMatch(MatchRecord match) {
        if (match.getId() == null) {
            match.setId(UUID.randomUUID().toString());
        }
        matches.put(match.getId(), match);
        return match;
    }

    public void deleteMatch(String id) {
        matches.remove(id);
    }

    // News methods
    public List<News> getAllNews() {
        return new ArrayList<>(news.values());
    }

    public Optional<News> getNewsById(Integer id) {
        return Optional.ofNullable(news.get(id));
    }

    public News saveNews(News newsItem) {
        if (newsItem.getId() == null) {
            newsItem.setId(newsIdCounter++);
        }
        news.put(newsItem.getId(), newsItem);
        return newsItem;
    }

    public void deleteNews(Integer id) {
        news.remove(id);
    }

    // Post methods
    public List<Post> getAllPosts() {
        return new ArrayList<>(posts.values());
    }

    public Optional<Post> getPostById(Integer id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post savePost(Post post) {
        if (post.getId() == null) {
            post.setId(postIdCounter++);
        }
        posts.put(post.getId(), post);
        return post;
    }

    public void deletePost(Integer id) {
        posts.remove(id);
    }

    // Comment methods
    public List<Comment> getAllComments() {
        return new ArrayList<>(comments.values());
    }

    public List<Comment> getCommentsByPostId(Integer postId) {
        return comments.values().stream()
                .filter(comment -> comment.getPost() != null && comment.getPost().getId().equals(postId))
                .collect(Collectors.toList());
    }

    public Optional<Comment> getCommentById(Integer id) {
        return Optional.ofNullable(comments.get(id));
    }

    public Comment saveComment(Comment comment) {
        if (comment.getId() == null) {
            comment.setId(commentIdCounter++);
        }
        comments.put(comment.getId(), comment);
        return comment;
    }

    public void deleteComment(Integer id) {
        comments.remove(id);
    }

    // User methods
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public Optional<User> getUserById(Integer id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> getUserByUsername(String username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }

    public User saveUser(User user) {
        if (user.getId() == null) {
            user.setId(userIdCounter++);
        }
        users.put(user.getId(), user);
        return user;
    }

    public void deleteUser(Integer id) {
        users.remove(id);
    }

    // Clear all data
    public void clearAll() {
        teams.clear();
        players.clear();
        matches.clear();
        news.clear();
        posts.clear();
        comments.clear();
        users.clear();
        
        teamIdCounter = 1;
        playerIdCounter = 1;
        newsIdCounter = 1;
        postIdCounter = 1;
        commentIdCounter = 1;
        userIdCounter = 1;
    }
}