$(document).ready(function () {
	var postId = $('#detail_post_id').attr("value");
	console.log("postId - " + postId);

	$.ajax({
		url: "/post?id=" + postId
	}).then(function (data) {
		console.log(data);
		$('#detail_title').text(data.title);
		$('#detail_user').text(data.user);
		var dateText = data.updtDateFormatted || data.updtDate || '';
		$('#detail_date').text(dateText);
		$('#detail_content').text(data.content);
	}, function (err) {
		console.log(err.responseJSON);
	});

	$.ajax({
		url: "/comments?post_id=" + postId
	}).then(function (data) {
		$.each(data, function (index, e) {
			var media = $('<div>').addClass('media mb-4');
			var mediaBody = $('<div>').addClass('media-body');
			var h5 = $('<h5>').addClass('mt-0').text(e.user);
			var commentText = $('<div>').text(e.comment);
			var commentDate = $('<small>').addClass('text-muted d-block').text(e.regDateFormatted || e.regDate || '');
			mediaBody.append(h5, commentText, commentDate);
			media.append(mediaBody);
			$('#comments').append(media);
		});
		console.log(data);
	}, function (err) {
		console.log(err.responseJSON);
	});


	$('#detail_delete_btn').click(function () {
		var postId = $('#detail_post_id').attr("value");
		console.log("delete button click! - " + postId);
		$.ajax({
			url: "/post?id=" + postId,
			method: "DELETE"
		}).then(function (data) {
			window.location.href = '/';
		}, function (err) {
			alert(err.responseJSON);
		});
	});

	$('#modify_post_btn').click(function () {
		var postId = $('#detail_post_id').attr("value");
		var title = $('#modify_title_text').val();
		var content = $('#modify_content_text').val();

		console.log(postId);
		console.log(title);
		console.log(content);

		if (!title || !title.trim()) { alert('Title is required'); return; }
		if (!content || !content.trim()) { alert('Content is required'); return; }

		var param = {
			id: postId,
			title: title,
			content: content
		}

		$.ajax({
			url: "/post",
			method: "PUT",
			dataType: 'json',
			contentType: 'application/json',
			data: JSON.stringify(param)
		}).then(function (data) {
			window.location.href = '/page/detail/' + postId;
		}, function (err) {
			alert(err.responseJSON);
		});
	});

	$('#create_comment_btn').click(function () {
		var postId = $('#detail_post_id').attr("value");
		var user = $('#comment_user_text').val();
		var comment = $('#comment_text').val();

		console.log(postId);
		console.log(user);
		console.log(comment);

		if (!user || !user.trim()) { alert('User is required'); return; }
		if (!comment || !comment.trim()) { alert('Comment is required'); return; }

		var param = {
			postId: postId,
			user: user,
			comment: comment
		}

		$.ajax({
			url: "/comment",
			method: "POST",
			dataType: 'json',
			contentType: 'application/json',
			data: JSON.stringify(param)
		}).then(function (data) {
			window.location.href = '/page/detail/' + postId;
		}, function (err) {
			alert(err.responseJSON);
		});
	});
});