package com.blog.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * DTO for Comment creation requests
 * Used to avoid exposing persistent entity directly (SonarQube S4684)
 */
public class CommentRequestDto {
    private Long id;

    @NotNull
    private Long postId;

    @NotBlank
    @Size(max = 100)
    private String user;

    @NotBlank
    @Size(max = 1000)
    private String comment;

    // Default constructor for Jackson JSON deserialization
    public CommentRequestDto() {
        // intentionally empty
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
