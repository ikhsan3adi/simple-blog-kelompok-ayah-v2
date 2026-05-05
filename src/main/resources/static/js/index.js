$(document).ready(function () {
	$.ajax({
		url: "/posts"
	}).then(function (data) {
		$.each(data, function (index, e) {
			var card = $('<div>').addClass('card mb-4');
			var body = $('<div>').addClass('card-body');
			var titleEl = $('<h2>').addClass('card-title').text(e.title);
			var contentEl = $('<p>').addClass('card-text').text(e.content);
			var link = $('<a>').addClass('btn btn-primary').attr('href', '/page/detail/' + e.id).html('Read More &rarr;');
			body.append(titleEl, contentEl, link);
			var dateText = e.updtDateFormatted || e.updtDate || '';
			var footer = $('<div>').addClass('card-footer text-muted').text('Posted on ' + dateText + ' by ' + e.user);
			card.append(body, footer);
			$('#posts').append(card);
		});
		console.log(data);
	}, function (err) {
		console.log(err.responseJSON);
	});

	$('#save_post_btn').click(function () {
		var user = $('#create_user_text').val();
		var title = $('#create_title_text').val();
		var content = $('#create_content_text').val();

		console.log(user);
		console.log(title);
		console.log(content);

		if (!user || !user.trim()) { alert('User is required'); return; }
		if (!title || !title.trim()) { alert('Title is required'); return; }
		if (!content || !content.trim()) { alert('Content is required'); return; }

		var param = {
			user: user,
			title: title,
			content: content
		}

		$.ajax({
			url: "/post",
			method: "POST",
			dataType: 'json',
			contentType: 'application/json',
			data: JSON.stringify(param)
		}).then(function (data) {
			window.location.href = '/';
		}, function (err) {
			alert(err.responseJSON);
		});
	});
});