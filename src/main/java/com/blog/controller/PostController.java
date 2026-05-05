package com.blog.controller;

import java.util.List;
import java.util.ArrayList;
import org.springframework.web.util.HtmlUtils;
import javax.validation.Valid;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.PostRequestDto;
import com.blog.service.PostService;
import com.blog.vo.Post;
import com.blog.vo.Result;

@RestController
public class PostController {
	Logger log = LoggerFactory.getLogger(this.getClass());

	private static final String SUCCESS_STR = "Success";
	private static final String FAIL_STR = "Fail";

	private final PostService postService;

	public PostController(PostService postService) {
		this.postService = postService;
	}

	@GetMapping("/post")
	public Post getPost(@RequestParam("id") Long id) {
		return escapePost(postService.getPost(id));
	}

	@GetMapping("/posts")
	public List<Post> getPosts() {
		return escapePosts(postService.getPosts());
	}

	@GetMapping("/posts/updtdate/asc")
	public List<Post> getPostsOrderByUpdtAsc() {
		return escapePosts(postService.getPostsOrderByUpdtAsc());
	}

	@GetMapping("/posts/regdate/desc")
	public List<Post> getPostsOrderByRegDesc() {
		return escapePosts(postService.getPostsOrderByRegDesc());
	}

	@GetMapping("/posts/search/title")
	public List<Post> searchByTitle(@RequestParam("query") String query) {
		return escapePosts(postService.searchPostByTitle(query));
	}

	// for Exercise 4-4
	@GetMapping("/posts/search/content")
	public List<Post> searchByContent(@RequestParam("query") String query) {
		return escapePosts(postService.searchPostByContent(query));
	}

	private Post escapePost(Post p) {
		if (p == null) return null;
		Post out = new Post();
		out.setId(p.getId());
		out.setUser(HtmlUtils.htmlEscape(p.getUser() == null ? "" : p.getUser()));
		out.setTitle(HtmlUtils.htmlEscape(p.getTitle() == null ? "" : p.getTitle()));
		out.setContent(HtmlUtils.htmlEscape(p.getContent() == null ? "" : p.getContent()));
		out.setRegDate(p.getRegDate());
		out.setUpdtDate(p.getUpdtDate());
		return out;
	}

	private List<Post> escapePosts(List<Post> posts) {
		if (posts == null) return posts;
		List<Post> out = new ArrayList<>();
		for (Post p : posts) {
			out.add(escapePost(p));
		}
		return out;
	}

	@PostMapping("/post")
	public Object savePost(HttpServletResponse response, @Valid @RequestBody PostRequestDto postDto) {
		Post post = new Post(postDto.getUser(), postDto.getTitle(), postDto.getContent());
		boolean isSuccess = postService.savePost(post);

		if (isSuccess) {
			return new Result(200, SUCCESS_STR);
		} else {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return new Result(500, FAIL_STR);
		}
	}

	@DeleteMapping("/post")
	public Object deletePost(HttpServletResponse response, @RequestParam("id") Long id) {
		boolean isSuccess = postService.deletePost(id);

		log.info("id ::: {}", id);

		if (isSuccess) {
			return new Result(200, SUCCESS_STR);
		} else {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return new Result(500, FAIL_STR);
		}
	}

	@PutMapping("/post")
	public Object modifyPost(HttpServletResponse response, @RequestBody PostRequestDto postDto) {
		Post post = new Post(postDto.getId(), postDto.getTitle(), postDto.getContent());
		boolean isSuccess = postService.updatePost(post);

		if (isSuccess) {
			return new Result(200, SUCCESS_STR);
		} else {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			return new Result(500, FAIL_STR);
		}
	}
}
