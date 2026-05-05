package com.blog.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.blog.service.PostService;
import com.blog.vo.Post;

/**
 * Unit Test for PostController using MockMvc
 * TC-UNIT-11 to TC-UNIT-15
 */
@RunWith(SpringRunner.class)
@WebMvcTest(PostController.class)
public class PostControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private PostService postService;

        private Post samplePost;

        @Before
        public void setUp() {
                samplePost = new Post(1L, "TestUser", "Test Title", "Test Content");
        }

        /**
         * TC-UNIT-11: GET /posts - Status 200 + JSON list
         */
        @Test
        public void testGetAllPosts() throws Exception {
                // Given
                List<Post> posts = Arrays.asList(
                                new Post(1L, "User1", "Title1", "Content1"),
                                new Post(2L, "User2", "Title2", "Content2"));
                when(postService.getPosts()).thenReturn(posts);

                // When & Then
                mockMvc.perform(get("/posts"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                                .andExpect(jsonPath("$", hasSize(2)))
                                .andExpect(jsonPath("$[0].title", is("Title1")))
                                .andExpect(jsonPath("$[1].title", is("Title2")));

                verify(postService, times(1)).getPosts();
        }

        /**
         * TC-UNIT-12: GET /post?id=1 - Status 200 + JSON post
         */
        @Test
        public void testGetPostById_Success() throws Exception {
                // Given
                when(postService.getPost(1L)).thenReturn(samplePost);

                // When & Then
                mockMvc.perform(get("/post").param("id", "1"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                                .andExpect(jsonPath("$.id", is(1)))
                                .andExpect(jsonPath("$.title", is("Test Title")))
                                .andExpect(jsonPath("$.content", is("Test Content")));

                verify(postService, times(1)).getPost(1L);
        }

        /**
         * TC-UNIT-12: GET /post?id=999 - Post not found (null returned)
         */
        @Test
        public void testGetPostById_NotFound() throws Exception {
                // Given
                when(postService.getPost(999L)).thenReturn(null);

                // When & Then
                mockMvc.perform(get("/post").param("id", "999"))
                                .andExpect(status().isOk())
                                .andExpect(content().string(""));

                verify(postService, times(1)).getPost(999L);
        }

        /**
         * TC-UNIT-13: POST /post valid - Status 201 + JSON created
         */
        @Test
        public void testCreatePost_Success() throws Exception {
                // Given
                when(postService.savePost(any())).thenReturn(true);

                String jsonRequest = "{\"user\":\"TestUser\",\"title\":\"New Post\",\"content\":\"New Content\"}";

                // When & Then
                mockMvc.perform(post("/post")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonRequest))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code", is(200)))
                                .andExpect(jsonPath("$.message", is("Success")));

                verify(postService, times(1)).savePost(any());
        }

        /**
         * TC-UNIT-13: POST /post - Save fails (500 error)
         */
        @Test
        public void testCreatePost_Fail() throws Exception {
                // Given
                when(postService.savePost(any())).thenReturn(false);

                String jsonRequest = "{\"user\":\"TestUser\",\"title\":\"New Post\",\"content\":\"New Content\"}";

                // When & Then
                mockMvc.perform(post("/post")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonRequest))
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.code", is(500)))
                                .andExpect(jsonPath("$.message", is("Fail")));

                verify(postService, times(1)).savePost(any());
        }

        /**
         * TC-UNIT-14: PUT /post - Status 200 + JSON updated
         */
        @Test
        public void testUpdatePost_Success() throws Exception {
                // Given
                when(postService.updatePost(any())).thenReturn(true);

                String jsonRequest = "{\"id\":1,\"title\":\"Updated Title\",\"content\":\"Updated Content\"}";

                // When & Then
                mockMvc.perform(put("/post")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonRequest))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code", is(200)))
                                .andExpect(jsonPath("$.message", is("Success")));

                verify(postService, times(1)).updatePost(any());
        }

        /**
         * TC-UNIT-14: PUT /post - Update fails (500 error)
         */
        @Test
        public void testUpdatePost_Fail() throws Exception {
                // Given
                when(postService.updatePost(any())).thenReturn(false);

                String jsonRequest = "{\"id\":999,\"title\":\"Updated Title\",\"content\":\"Updated Content\"}";

                // When & Then
                mockMvc.perform(put("/post")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonRequest))
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.code", is(500)))
                                .andExpect(jsonPath("$.message", is("Fail")));

                verify(postService, times(1)).updatePost(any());
        }

        /**
         * TC-UNIT-15: DELETE /post?id=1 - Status 200
         */
        @Test
        public void testDeletePost_Success() throws Exception {
                // Given
                when(postService.deletePost(1L)).thenReturn(true);

                // When & Then
                mockMvc.perform(delete("/post").param("id", "1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.code", is(200)))
                                .andExpect(jsonPath("$.message", is("Success")));

                verify(postService, times(1)).deletePost(1L);
        }

        /**
         * TC-UNIT-15: DELETE /post?id=999 - Delete fails (500 error)
         */
        @Test
        public void testDeletePost_Fail() throws Exception {
                // Given
                when(postService.deletePost(999L)).thenReturn(false);

                // When & Then
                mockMvc.perform(delete("/post").param("id", "999"))
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.code", is(500)))
                                .andExpect(jsonPath("$.message", is("Fail")));

                verify(postService, times(1)).deletePost(999L);
        }

        /**
         * Additional Test: GET /posts/updtdate/asc
         */
        @Test
        public void testGetPostsOrderByUpdtAsc() throws Exception {
                // Given
                List<Post> posts = Arrays.asList(
                                new Post(1L, "User1", "Title1", "Content1"),
                                new Post(2L, "User2", "Title2", "Content2"));
                when(postService.getPostsOrderByUpdtAsc()).thenReturn(posts);

                // When & Then
                mockMvc.perform(get("/posts/updtdate/asc"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(2)));

                verify(postService, times(1)).getPostsOrderByUpdtAsc();
        }

        /**
         * Additional Test: GET /posts/search/title
         */
        @Test
        public void testSearchByTitle() throws Exception {
                // Given
                String query = "Spring";
                List<Post> posts = Arrays.asList(
                                new Post(1L, "User1", "Spring Boot", "Content1"));
                when(postService.searchPostByTitle(query)).thenReturn(posts);

                // When & Then
                mockMvc.perform(get("/posts/search/title").param("query", query))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].title", is("Spring Boot")));

                verify(postService, times(1)).searchPostByTitle(query);
        }

        /**
         * Additional Test: GET /posts/search/content
         */
        @Test
        public void testSearchByContent() throws Exception {
                // Given
                String query = "tutorial";
                List<Post> posts = Arrays.asList(
                                new Post(1L, "User1", "Title1", "This is a tutorial"));
                when(postService.searchPostByContent(query)).thenReturn(posts);

                // When & Then
                mockMvc.perform(get("/posts/search/content").param("query", query))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)));

                verify(postService, times(1)).searchPostByContent(query);
        }
}
