package com.blog.integration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import com.blog.repository.CommentJpaRepository;
import com.blog.repository.PostJpaRepository;
import com.blog.vo.Comment;
import com.blog.vo.Post;

/**
 * Integration Test for Simple Blog Application
 * TC-INT-01 to TC-INT-06
 * Tests: Controller → Service → Repository → H2 Database
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BlogIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PostJpaRepository postJpaRepository;

    @Autowired
    private CommentJpaRepository commentJpaRepository;

    private static final String BASE_URL = "/";

    @Before
    public void setUp() {
        // Clean database before each test
        try {
            commentJpaRepository.deleteAll();
            postJpaRepository.deleteAll();
        } catch (Exception e) {
            // Ignore if tables don't exist
        }
    }

    @After
    public void tearDown() {
        // Clean database after each test
        try {
            commentJpaRepository.deleteAll();
            postJpaRepository.deleteAll();
        } catch (Exception e) {
            // Ignore if tables don't exist
        }
    }

    /**
     * TC-INT-01: Create Post via Controller → DB
     * Data tersimpan di H2 database
     */
    @Test
    public void testCreatePost_FullFlow() {
        // Given
        Post newPost = new Post("TestUser", "Integration Test Title", "Integration Test Content");
        HttpEntity<Post> request = new HttpEntity<>(newPost);

        // When - Create post via REST API
        ResponseEntity<Map> response = restTemplate.postForEntity(
                BASE_URL + "post", request, Map.class);

        // Then - Verify response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().get("code"));

        // Verify data in database
        List<Post> posts = postJpaRepository.findAll();
        assertEquals(1, posts.size());
        assertEquals("Integration Test Title", posts.get(0).getTitle());
        assertEquals("TestUser", posts.get(0).getUser());
    }

    /**
     * TC-INT-02: Get All Posts - List dari DB
     */
    @Test
    public void testGetAllPosts_FromDatabase() {
        // Given - Insert posts directly to database
        Post post1 = new Post("User1", "Title 1", "Content 1");
        Post post2 = new Post("User2", "Title 2", "Content 2");
        postJpaRepository.save(post1);
        postJpaRepository.save(post2);

        // When - Get posts via REST API
        ResponseEntity<List> response = restTemplate.getForEntity(
                BASE_URL + "posts", List.class);

        // Then - Verify response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }

    /**
     * TC-INT-03: Update Post - Data terupdate di DB
     */
    @Test
    public void testUpdatePost_FullFlow() {
        // Given - Insert post first
        Post existingPost = new Post("TestUser", "Original Title", "Original Content");
        Post savedPost = postJpaRepository.save(existingPost);
        Long postId = savedPost.getId();

        // Update data
        Post updatePost = new Post(postId, "Updated Title", "Updated Content");
        HttpEntity<Post> request = new HttpEntity<>(updatePost);

        // When - Update via REST API
        ResponseEntity<Map> response = restTemplate.exchange(
                BASE_URL + "post", HttpMethod.PUT, request, Map.class);

        // Then - Verify response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().get("code"));

        // Verify data updated in database
        Post updatedPost = postJpaRepository.findOneById(postId);
        assertNotNull(updatedPost);
        assertEquals("Updated Title", updatedPost.getTitle());
        assertEquals("Updated Content", updatedPost.getContent());
    }

    /**
     * TC-INT-04: Delete Post - Data terhapus dari DB
     */
    @Test
    public void testDeletePost_FullFlow() {
        // Given - Insert post first
        Post existingPost = new Post("TestUser", "Title to Delete", "Content to Delete");
        Post savedPost = postJpaRepository.save(existingPost);
        Long postId = savedPost.getId();

        // Verify post exists
        assertNotNull(postJpaRepository.findOneById(postId));

        // When - Delete via REST API
        ResponseEntity<Map> response = restTemplate.exchange(
                BASE_URL + "post?id=" + postId, HttpMethod.DELETE, null, Map.class);

        // Then - Verify response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().get("code"));

        // Verify data deleted from database
        Post deletedPost = postJpaRepository.findOneById(postId);
        assertNull(deletedPost);
    }

    /**
     * TC-INT-05: Create Post + Add Comment - Relasi post-comment OK
     */
    @Test
    public void testCreatePostAndComment_FullFlow() {
        // Given - Create a post
        Post newPost = new Post("TestUser", "Post with Comments", "Content");
        Post savedPost = postJpaRepository.save(newPost);
        Long postId = savedPost.getId();

        // Create comment via REST API
        Comment newComment = new Comment(postId, "Commenter", "Great post!");
        HttpEntity<Comment> commentRequest = new HttpEntity<>(newComment);

        // When - Add comment via REST API (endpoint: /comment)
        ResponseEntity<Map> commentResponse = restTemplate.postForEntity(
                BASE_URL + "comment", commentRequest, Map.class);

        // Then - Verify comment response
        assertEquals(HttpStatus.OK, commentResponse.getStatusCode());
        assertNotNull(commentResponse.getBody());
        assertEquals(200, commentResponse.getBody().get("code"));

        // Verify comment in database
        List<Comment> comments = commentJpaRepository.findAllByPostIdOrderByRegDateDesc(postId);
        assertEquals(1, comments.size());
        assertEquals("Great post!", comments.get(0).getComment());
        assertEquals("Commenter", comments.get(0).getUser());

        // Verify post still exists
        Post post = postJpaRepository.findOneById(postId);
        assertNotNull(post);
        assertEquals("Post with Comments", post.getTitle());
    }

    /**
     * TC-INT-06: Get non-existent post - Return 404 / empty
     */
    @Test
    public void testGetNonExistentPost() {
        // Given - No posts in database (clean state)
        Long nonExistentId = 999999L;

        // When - Try to get non-existent post
        ResponseEntity<Post> response = restTemplate.getForEntity(
                BASE_URL + "post?id=" + nonExistentId, Post.class);

        // Then - Verify response (should return empty body)
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    /**
     * Additional: Search posts by title
     */
    @Test
    public void testSearchPostsByTitle() {
        // Given - Insert posts
        Post post1 = new Post("User1", "Spring Boot Tutorial", "Content 1");
        Post post2 = new Post("User2", "Spring Data JPA Guide", "Content 2");
        Post post3 = new Post("User3", "Java Basics", "Content 3");
        postJpaRepository.save(post1);
        postJpaRepository.save(post2);
        postJpaRepository.save(post3);

        // When - Search via REST API
        ResponseEntity<List> response = restTemplate.getForEntity(
                BASE_URL + "posts/search/title?query=Spring", List.class);

        // Then - Verify response
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }
}
