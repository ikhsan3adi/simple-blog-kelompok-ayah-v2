package com.blog.controller;

import java.util.List;
import java.util.ArrayList;
import org.springframework.web.util.HtmlUtils;
import javax.validation.Valid;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.CommentRequestDto;
import com.blog.service.CommentService;
import com.blog.vo.Comment;
import com.blog.vo.Result;

@RestController
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping("/comment")
	public Object saveComment(HttpServletResponse response, @Valid @RequestBody CommentRequestDto commentDto) {
		Comment comment = new Comment(commentDto.getPostId(), commentDto.getUser(), commentDto.getComment());
		// Use getComment() to match entity field name
		boolean isSuccess = commentService.saveComment(comment);

		if (isSuccess) {
			return new Result(200, "Success");
		} else {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return new Result(500, "Fail");
		}
	}

	// for Exercise 4-1
	@GetMapping("/comments")
	public List<Comment> getComments(@RequestParam("post_id") Long postId) {
		return escapeComments(commentService.getCommentList(postId));
	}

	// for Exercise 4-2
	@GetMapping("/comment")
	public Comment getComment(@RequestParam("id") Long id) {
		return escapeComment(commentService.getComment(id));
	}

	// for Exercise 4-3
	@DeleteMapping("/comment")
	public Object deleteComments(HttpServletResponse response, @RequestParam("id") Long id) {
		boolean isSuccess = commentService.deleteComment(id);

		if (isSuccess) {
			return new Result(200, "Success");
		} else {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return new Result(500, "Fail");
		}
	}

	// for Exercise 4-5
	@GetMapping("/comments/search")
	public List<Comment> searchComments(@RequestParam("post_id") Long postId, @RequestParam("query") String query) {
		return escapeComments(commentService.searchCommentList(postId, query));
	}

	private Comment escapeComment(Comment c) {
		if (c == null) return null;
		Comment out = new Comment();
		out.setId(c.getId());
		out.setPostId(c.getPostId());
		out.setUser(HtmlUtils.htmlEscape(c.getUser() == null ? "" : c.getUser()));
		out.setComment(HtmlUtils.htmlEscape(c.getComment() == null ? "" : c.getComment()));
		out.setRegDate(c.getRegDate());
		return out;
	}

	private List<Comment> escapeComments(List<Comment> comments) {
		if (comments == null) return comments;
		List<Comment> out = new ArrayList<>();
		for (Comment c : comments) {
			out.add(escapeComment(c));
		}
		return out;
	}
}
