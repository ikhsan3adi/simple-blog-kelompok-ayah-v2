package com.blog.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.blog.repository.CommentJpaRepository;
import com.blog.vo.Comment;

/**
 * Unit Test for CommentService
 * TC-UNIT-08 to TC-UNIT-10
 */
public class CommentServiceTest {

    @Mock
    private CommentJpaRepository commentJpaRepository;

    @InjectMocks
    private CommentService commentService;

    private AutoCloseable mocks;

    @Before
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @After
    public void tearDown() throws Exception {
        mocks.close();
    }

    /**
     * TC-UNIT-08: getCommentsByPostId(1L) - Ambil komentar by post
     */
    @Test
    public void testGetCommentsByPostId() {
        // Given
        Long postId = 1L;
        Comment comment1 = new Comment(postId, "User1", "Great post!");
        Comment comment2 = new Comment(postId, "User2", "Thanks for sharing");
        List<Comment> expectedComments = Arrays.asList(comment1, comment2);

        when(commentJpaRepository.findAllByPostIdOrderByRegDateDesc(postId)).thenReturn(expectedComments);

        // When
        List<Comment> actualComments = commentService.getCommentList(postId);

        // Then
        assertNotNull(actualComments);
        assertEquals(2, actualComments.size());
        assertEquals("Great post!", actualComments.get(0).getComment());
        assertEquals("Thanks for sharing", actualComments.get(1).getComment());
        verify(commentJpaRepository, times(1)).findAllByPostIdOrderByRegDateDesc(postId);
    }

    /**
     * TC-UNIT-08: getCommentsByPostId - Tidak ada komentar
     */
    @Test
    public void testGetCommentsByPostId_Empty() {
        // Given
        Long postId = 999L;

        when(commentJpaRepository.findAllByPostIdOrderByRegDateDesc(postId)).thenReturn(Arrays.asList());

        // When
        List<Comment> actualComments = commentService.getCommentList(postId);

        // Then
        assertNotNull(actualComments);
        assertTrue(actualComments.isEmpty());
        verify(commentJpaRepository, times(1)).findAllByPostIdOrderByRegDateDesc(postId);
    }

    /**
     * TC-UNIT-09: createComment(1L, comment) - Tambah komentar sukses
     */
    @Test
    public void testCreateComment_Success() {
        // Given
        Long postId = 1L;
        Comment newComment = new Comment(postId, "User1", "Nice article!");
        Comment savedComment = new Comment(postId, "User1", "Nice article!");
        savedComment.setId(1L);

        when(commentJpaRepository.save(newComment)).thenReturn(savedComment);

        // When
        boolean result = commentService.saveComment(newComment);

        // Then
        assertTrue(result);
        verify(commentJpaRepository, times(1)).save(newComment);
    }

    /**
     * TC-UNIT-09: createComment - Save gagal (return null)
     */
    @Test
    public void testCreateComment_Fail() {
        // Given
        Long postId = 1L;
        Comment newComment = new Comment(postId, "User1", "Nice article!");

        when(commentJpaRepository.save(newComment)).thenReturn(null);

        // When
        boolean result = commentService.saveComment(newComment);

        // Then
        assertFalse(result);
        verify(commentJpaRepository, times(1)).save(newComment);
    }

    /**
     * TC-UNIT-10: createComment dengan karakter spesial - Handle special chars
     */
    @Test
    public void testCreateComment_SpecialCharacters() {
        // Given
        Long postId = 1L;
        String specialComment = "Great post! <script>alert('xss')</script> \"' OR 1=1--\"";
        Comment newComment = new Comment(postId, "User1", specialComment);
        Comment savedComment = new Comment(postId, "User1", specialComment);
        savedComment.setId(1L);

        when(commentJpaRepository.save(newComment)).thenReturn(savedComment);

        // When
        boolean result = commentService.saveComment(newComment);

        // Then
        assertTrue(result);
        assertEquals(specialComment, savedComment.getComment());
        verify(commentJpaRepository, times(1)).save(newComment);
    }

    /**
     * TC-UNIT-10: createComment dengan emoji - Handle emoji
     */
    @Test
    public void testCreateComment_WithEmoji() {
        // Given
        Long postId = 1L;
        String emojiComment = "Great post! 🔥🚀👍";
        Comment newComment = new Comment(postId, "User1", emojiComment);
        Comment savedComment = new Comment(postId, "User1", emojiComment);
        savedComment.setId(1L);

        when(commentJpaRepository.save(newComment)).thenReturn(savedComment);

        // When
        boolean result = commentService.saveComment(newComment);

        // Then
        assertTrue(result);
        assertEquals(emojiComment, savedComment.getComment());
        verify(commentJpaRepository, times(1)).save(newComment);
    }

    /**
     * Additional Test: getComment by ID
     */
    @Test
    public void testGetCommentById_Found() {
        // Given
        Long commentId = 1L;
        Comment expectedComment = new Comment(1L, "User1", "Test comment");
        expectedComment.setId(commentId);

        when(commentJpaRepository.findOneById(commentId)).thenReturn(expectedComment);

        // When
        Comment actualComment = commentService.getComment(commentId);

        // Then
        assertNotNull(actualComment);
        assertEquals(commentId, actualComment.getId());
        assertEquals("Test comment", actualComment.getComment());
        verify(commentJpaRepository, times(1)).findOneById(commentId);
    }

    /**
     * Additional Test: deleteComment
     */
    @Test
    public void testDeleteComment_Success() {
        // Given
        Long commentId = 1L;
        Comment existingComment = new Comment(1L, "User1", "Test comment");
        existingComment.setId(commentId);

        when(commentJpaRepository.findOneById(commentId)).thenReturn(existingComment);
        doNothing().when(commentJpaRepository).deleteById(commentId);

        // When
        boolean result = commentService.deleteComment(commentId);

        // Then
        assertTrue(result);
        verify(commentJpaRepository, times(1)).findOneById(commentId);
        verify(commentJpaRepository, times(1)).deleteById(commentId);
    }

    /**
     * Additional Test: deleteComment - Not found
     */
    @Test
    public void testDeleteComment_NotFound() {
        // Given
        Long commentId = 999L;

        when(commentJpaRepository.findOneById(commentId)).thenReturn(null);

        // When
        boolean result = commentService.deleteComment(commentId);

        // Then
        assertFalse(result);
        verify(commentJpaRepository, times(1)).findOneById(commentId);
        verify(commentJpaRepository, never()).deleteById(anyLong());
    }

    /**
     * Additional Test: searchCommentList
     */
    @Test
    public void testSearchCommentList() {
        // Given
        Long postId = 1L;
        String query = "thanks";
        Comment comment1 = new Comment(postId, "User1", "Thanks for the info");
        Comment comment2 = new Comment(postId, "User2", "Many thanks!");
        List<Comment> expectedComments = Arrays.asList(comment1, comment2);

        when(commentJpaRepository.findByPostIdAndCommentContainingOrderByRegDateDesc(postId, query))
                .thenReturn(expectedComments);

        // When
        List<Comment> actualComments = commentService.searchCommentList(postId, query);

        // Then
        assertNotNull(actualComments);
        assertEquals(2, actualComments.size());
        verify(commentJpaRepository, times(1))
                .findByPostIdAndCommentContainingOrderByRegDateDesc(postId, query);
    }
}
