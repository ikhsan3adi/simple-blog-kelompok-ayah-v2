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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.blog.service.CommentService;
import com.blog.vo.Comment;

/**
 * Unit Test for CommentController
 * TC-UNIT-16 to TC-UNIT-20
 */
@RunWith(SpringRunner.class)
@WebMvcTest(CommentController.class)
public class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommentService commentService;

    /**
     * TC-UNIT-16: GET /comments?post_id=1 - Return list komentar
     */
    @Test
    public void testGetCommentsByPostId() throws Exception {
        // Given
        Long postId = 1L;
        Comment comment1 = new Comment(postId, "User1", "Great post!");
        Comment comment2 = new Comment(postId, "User2", "Thanks for sharing");
        when(commentService.getCommentList(postId)).thenReturn(Arrays.asList(comment1, comment2));

        // When & Then
        mockMvc.perform(get("/comments").param("post_id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].comment", is("Great post!")))
                .andExpect(jsonPath("$[1].comment", is("Thanks for sharing")));

        verify(commentService, times(1)).getCommentList(1L);
    }

    /**
     * TC-UNIT-16: GET /comments?post_id=999 - Return empty list
     */
    @Test
    public void testGetCommentsByPostId_Empty() throws Exception {
        // Given
        Long postId = 999L;
        when(commentService.getCommentList(postId)).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/comments").param("post_id", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(commentService, times(1)).getCommentList(999L);
    }

    /**
     * TC-UNIT-17: GET /comment?id=1 - Return single comment
     */
    @Test
    public void testGetCommentById_Found() throws Exception {
        // Given
        Long commentId = 1L;
        Comment comment = new Comment(1L, "User1", "Nice article!");
        when(commentService.getComment(commentId)).thenReturn(comment);

        // When & Then
        mockMvc.perform(get("/comment").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment", is("Nice article!")))
                .andExpect(jsonPath("$.user", is("User1")));

        verify(commentService, times(1)).getComment(1L);
    }

    /**
     * TC-UNIT-17: GET /comment?id=999 - Return null (not found)
     */
    @Test
    public void testGetCommentById_NotFound() throws Exception {
        // Given
        Long commentId = 999L;
        when(commentService.getComment(commentId)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/comment").param("id", "999"))
                .andExpect(status().isOk());

        verify(commentService, times(1)).getComment(999L);
    }

    /**
     * TC-UNIT-18: POST /comment - Create comment success
     */
    @Test
    public void testCreateComment_Success() throws Exception {
        // Given
        when(commentService.saveComment(any())).thenReturn(true);

        String jsonRequest = "{\"postId\":1,\"user\":\"TestUser\",\"comment\":\"Great post!\"}";

        // When & Then
        mockMvc.perform(post("/comment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Success")));

        verify(commentService, times(1)).saveComment(any());
    }

    /**
     * TC-UNIT-18: POST /comment - Create comment fails (500 error)
     */
    @Test
    public void testCreateComment_Fail() throws Exception {
        // Given
        when(commentService.saveComment(any())).thenReturn(false);

        String jsonRequest = "{\"postId\":1,\"user\":\"TestUser\",\"comment\":\"Great post!\"}";

        // When & Then
        mockMvc.perform(post("/comment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code", is(500)))
                .andExpect(jsonPath("$.message", is("Fail")));

        verify(commentService, times(1)).saveComment(any());
    }

    /**
     * TC-UNIT-19: DELETE /comment?id=1 - Delete success
     */
    @Test
    public void testDeleteComment_Success() throws Exception {
        // Given
        when(commentService.deleteComment(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/comment").param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("Success")));

        verify(commentService, times(1)).deleteComment(1L);
    }

    /**
     * TC-UNIT-19: DELETE /comment?id=999 - Delete fails (500 error)
     */
    @Test
    public void testDeleteComment_Fail() throws Exception {
        // Given
        when(commentService.deleteComment(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/comment").param("id", "999"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code", is(500)))
                .andExpect(jsonPath("$.message", is("Fail")));

        verify(commentService, times(1)).deleteComment(999L);
    }

    /**
     * TC-UNIT-20: GET /comments/search?post_id=1&query=great - Search comments
     */
    @Test
    public void testSearchComments() throws Exception {
        // Given
        Long postId = 1L;
        String query = "great";
        Comment comment1 = new Comment(postId, "User1", "Great article!");
        Comment comment2 = new Comment(postId, "User2", "Great explanation");
        when(commentService.searchCommentList(postId, query)).thenReturn(Arrays.asList(comment1, comment2));

        // When & Then
        mockMvc.perform(get("/comments/search")
                .param("post_id", "1")
                .param("query", "great"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].comment", is("Great article!")))
                .andExpect(jsonPath("$[1].comment", is("Great explanation")));

        verify(commentService, times(1)).searchCommentList(1L, "great");
    }

    /**
     * Additional: Search comments - no results
     */
    @Test
    public void testSearchComments_Empty() throws Exception {
        // Given
        Long postId = 1L;
        String query = "nonexistent";
        when(commentService.searchCommentList(postId, query)).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/comments/search")
                .param("post_id", "1")
                .param("query", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(commentService, times(1)).searchCommentList(1L, "nonexistent");
    }
}
