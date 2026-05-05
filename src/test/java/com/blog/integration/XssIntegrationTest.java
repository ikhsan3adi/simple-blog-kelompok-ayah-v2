package com.blog.integration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import com.blog.repository.CommentJpaRepository;
import com.blog.repository.PostJpaRepository;
import com.blog.vo.Comment;
import com.blog.vo.Post;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class XssIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PostJpaRepository postJpaRepository;

    @Autowired
    private CommentJpaRepository commentJpaRepository;

    private static final String BASE_URL = "/";

    @Before
    public void setUp() {
        try {
            commentJpaRepository.deleteAll();
            postJpaRepository.deleteAll();
        } catch (Exception e) {
            // intentionally empty
        }
    }

    @After
    public void tearDown() {
        try {
            commentJpaRepository.deleteAll();
            postJpaRepository.deleteAll();
        } catch (Exception e) {
            // intentionally empty
        }
    }

    @Test
    public void testCommentXssIsEscapedInResponse() {
        // Given - create a post
        Post savedPost = postJpaRepository.save(new Post("XssUser", "XSS Title", "XSS Content"));
        Long postId = savedPost.getId();

        // When - create comment with script tag
        Comment newComment = new Comment(postId, "BadUser", "Hello <script>alert('xss')</script>");
        HttpEntity<Comment> commentRequest = new HttpEntity<>(newComment);
        ResponseEntity<Map> commentResponse = restTemplate.postForEntity(BASE_URL + "comment", commentRequest, Map.class);

        // Then - comment saved and API returns OK
        assertEquals(HttpStatus.OK, commentResponse.getStatusCode());
        assertNotNull(commentResponse.getBody());
        assertEquals(200, commentResponse.getBody().get("code"));

        // When - GET comments via API
        ResponseEntity<List> getResp = restTemplate.getForEntity(BASE_URL + "comments?post_id=" + postId, List.class);

        // Then - response contains escaped script tag
        assertEquals(HttpStatus.OK, getResp.getStatusCode());
        assertNotNull(getResp.getBody());
        assertFalse(getResp.getBody().isEmpty());
        @SuppressWarnings("unchecked")
        Map<String, Object> first = (Map<String, Object>) getResp.getBody().get(0);
        String commentStr = (String) first.get("comment");
        assertFalse(commentStr.contains("<script>"));
        assertTrue(commentStr.contains("&lt;script&gt;"));
    }
}
