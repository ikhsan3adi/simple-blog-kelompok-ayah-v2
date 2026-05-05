package com.blog.vo;

import java.util.Date;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.ZonedDateTime;
import java.util.Locale;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Index;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "comment", indexes = { @Index(name = "idx_comment_post_id", columnList = "post_id") })
@SuppressWarnings("squid:S1700")
public class Comment {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id")
	private Long id;

	@Column(name = "post_id")
	private Long postId;

	@Column(name = "`user`")
	private String user;

	@Column(name = "comment")
	private String comment;

	@Column(name = "regDate")
	private Date regDate;

	public Comment() {
	}

	public Comment(Long postId, String user, String comment) {
		this.postId = postId;
		this.user = user;
		this.comment = comment;
		this.regDate = new Date();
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

	public Date getRegDate() {
		return regDate;
	}

	public void setRegDate(Date regDate) {
		this.regDate = regDate;
	}

	@JsonProperty("regDateFormatted")
	public String getRegDateFormatted() {
		if (this.regDate == null) return null;
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.ENGLISH);
		ZonedDateTime zdt = ZonedDateTime.ofInstant(this.regDate.toInstant(), ZoneId.systemDefault());
		return fmt.format(zdt);
	}
}
