package com.blog.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

import com.blog.repository.PostJpaRepository;
import com.blog.repository.PostRepository;
import com.blog.vo.Post;

/**
 * Unit Test for PostService
 * TC-UNIT-01 to TC-UNIT-07
 */
public class PostServiceTest {

    @Mock
    private PostJpaRepository jpaRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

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
     * TC-UNIT-01: getAllPosts() - Mengembalikan semua post
     */
    @Test
    public void testGetAllPosts() {
        // Given
        Post post1 = new Post(1L, "User1", "Title1", "Content1");
        Post post2 = new Post(2L, "User2", "Title2", "Content2");
        List<Post> expectedPosts = Arrays.asList(post1, post2);

        when(jpaRepository.findAllByOrderByUpdtDateDesc()).thenReturn(expectedPosts);

        // When
        List<Post> actualPosts = postService.getPosts();

        // Then
        assertNotNull(actualPosts);
        assertEquals(2, actualPosts.size());
        assertEquals("Title1", actualPosts.get(0).getTitle());
        assertEquals("Title2", actualPosts.get(1).getTitle());
        verify(jpaRepository, times(1)).findAllByOrderByUpdtDateDesc();
    }

    /**
     * TC-UNIT-02: getPostById(1L) - Post ditemukan
     */
    @Test
    public void testGetPostById_Found() {
        // Given
        Long postId = 1L;
        Post expectedPost = new Post(postId, "User1", "Title1", "Content1");

        when(jpaRepository.findOneById(postId)).thenReturn(expectedPost);

        // When
        Post actualPost = postService.getPost(postId);

        // Then
        assertNotNull(actualPost);
        assertEquals(postId, actualPost.getId());
        assertEquals("Title1", actualPost.getTitle());
        verify(jpaRepository, times(1)).findOneById(postId);
    }

    /**
     * TC-UNIT-03: getPostById(999L) - Post tidak ditemukan (return null)
     */
    @Test
    public void testGetPostById_NotFound() {
        // Given
        Long postId = 999L;

        when(jpaRepository.findOneById(postId)).thenReturn(null);

        // When
        Post actualPost = postService.getPost(postId);

        // Then
        assertNull(actualPost);
        verify(jpaRepository, times(1)).findOneById(postId);
    }

    /**
     * TC-UNIT-04: createPost(post) - Membuat post baru sukses
     */
    @Test
    public void testCreatePost_Success() {
        // Given
        Post newPost = new Post("User1", "New Title", "New Content");
        Post savedPost = new Post(1L, "User1", "New Title", "New Content");

        when(jpaRepository.save(newPost)).thenReturn(savedPost);

        // When
        boolean result = postService.savePost(newPost);

        // Then
        assertTrue(result);
        verify(jpaRepository, times(1)).save(newPost);
    }

    /**
     * TC-UNIT-05: createPost dengan null - Handle error
     */
    @Test
    public void testCreatePost_Null() {
        // When
        boolean result = postService.savePost(null);

        // Then
        assertFalse(result);
        verify(jpaRepository, times(0)).save(null);
    }

    /**
     * TC-UNIT-06: updatePost(1L, post) - Update post sukses
     */
    @Test
    public void testUpdatePost_Success() {
        // Given
        Long postId = 1L;
        Post existingPost = new Post(postId, "User1", "Old Title", "Old Content");
        Post updateParam = new Post(postId, "Updated Title", "Updated Content");

        when(jpaRepository.findOneById(postId)).thenReturn(existingPost);
        when(jpaRepository.save(existingPost)).thenReturn(existingPost);

        // When
        boolean result = postService.updatePost(updateParam);

        // Then
        assertTrue(result);
        assertEquals("Updated Title", existingPost.getTitle());
        assertEquals("Updated Content", existingPost.getContent());
        verify(jpaRepository, times(1)).findOneById(postId);
        verify(jpaRepository, times(1)).save(existingPost);
    }

    /**
     * TC-UNIT-06: updatePost - Post tidak ditemukan
     */
    @Test
    public void testUpdatePost_NotFound() {
        // Given
        Long postId = 999L;
        Post updateParam = new Post(postId, "Updated Title", "Updated Content");

        when(jpaRepository.findOneById(postId)).thenReturn(null);

        // When
        boolean result = postService.updatePost(updateParam);

        // Then
        assertFalse(result);
        verify(jpaRepository, times(1)).findOneById(postId);
        verify(jpaRepository, never()).save(any(Post.class));
    }

    /**
     * TC-UNIT-07: deletePost(1L) - Hapus post sukses
     */
    @Test
    public void testDeletePost_Success() {
        // Given
        Long postId = 1L;
        Post existingPost = new Post(postId, "User1", "Title", "Content");

        when(jpaRepository.findOneById(postId)).thenReturn(existingPost);
        doNothing().when(jpaRepository).deleteById(postId);

        // When
        boolean result = postService.deletePost(postId);

        // Then
        assertTrue(result);
        verify(jpaRepository, times(1)).findOneById(postId);
        verify(jpaRepository, times(1)).deleteById(postId);
    }

    /**
     * TC-UNIT-07: deletePost - Post tidak ditemukan
     */
    @Test
    public void testDeletePost_NotFound() {
        // Given
        Long postId = 999L;

        when(jpaRepository.findOneById(postId)).thenReturn(null);

        // When
        boolean result = postService.deletePost(postId);

        // Then
        assertFalse(result);
        verify(jpaRepository, times(1)).findOneById(postId);
        verify(jpaRepository, never()).deleteById(anyLong());
    }

    /**
     * Additional Test: searchPostByTitle
     */
    @Test
    public void testSearchPostByTitle() {
        // Given
        String query = "Spring";
        Post post1 = new Post(1L, "User1", "Spring Boot", "Content1");
        Post post2 = new Post(2L, "User2", "Spring Data", "Content2");
        List<Post> expectedPosts = Arrays.asList(post1, post2);

        when(jpaRepository.findByTitleContainingOrderByUpdtDateDesc(query)).thenReturn(expectedPosts);

        // When
        List<Post> actualPosts = postService.searchPostByTitle(query);

        // Then
        assertNotNull(actualPosts);
        assertEquals(2, actualPosts.size());
        verify(jpaRepository, times(1)).findByTitleContainingOrderByUpdtDateDesc(query);
    }
}
