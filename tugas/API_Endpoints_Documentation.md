# API Endpoints Documentation - Simple Blog
## For Functional Testing (Postman / Bruno)

**Base URL**: `http://localhost:8080`

---

## 1. POST Endpoints

### 1.1 Get Single Post
- **Method**: `GET`
- **URL**: `/post?id={postId}`
- **Query Param**: `id` (Long) - Post ID
- **Response Success (200)**:
```json
{
  "id": 1,
  "user": "testuser",
  "title": "Sample Title",
  "content": "Sample content here",
  "regDate": "2026-04-28T00:00:00.000+00:00",
  "updtDate": "2026-04-28T00:00:00.000+00:00"
}
```
- **Response Not Found**: Returns empty/null

### 1.2 Get All Posts
- **Method**: `GET`
- **URL**: `/posts`
- **Response Success (200)**:
```json
[
  {
    "id": 1,
    "user": "user1",
    "title": "Title 1",
    "content": "Content 1",
    "regDate": "2026-04-28T00:00:00.000+00:00",
    "updtDate": "2026-04-28T00:00:00.000+00:00"
  },
  {
    "id": 2,
    "user": "user2",
    "title": "Title 2",
    "content": "Content 2",
    "regDate": "2026-04-28T00:00:00.000+00:00",
    "updtDate": "2026-04-28T00:00:00.000+00:00"
  }
]
```

### 1.3 Get Posts Ordered by Update Date ASC
- **Method**: `GET`
- **URL**: `/posts/updtdate/asc`
- **Response**: Array of Post objects (sorted by updtDate ascending)

### 1.4 Get Posts Ordered by Reg Date DESC
- **Method**: `GET`
- **URL**: `/posts/regdate/desc`
- **Response**: Array of Post objects (sorted by regDate descending)

### 1.5 Search Posts by Title
- **Method**: `GET`
- **URL**: `/posts/search/title?query={searchTerm}`
- **Query Param**: `query` (String) - Search term for title
- **Response**: Array of matching Post objects
- **Example**: `/posts/search/title?query=Spring`

### 1.6 Search Posts by Content
- **Method**: `GET`
- **URL**: `/posts/search/content?query={searchTerm}`
- **Query Param**: `query` (String) - Search term for content
- **Response**: Array of matching Post objects
- **Example**: `/posts/search/content?query=boot`

### 1.7 Create Post
- **Method**: `POST`
- **URL**: `/post`
- **Content-Type**: `application/json`
- **Request Body**:
```json
{
  "user": "testuser",
  "title": "My New Post",
  "content": "This is the content of my new post"
}
```
- **Response Success (200)**:
```json
{
  "result": 200,
  "message": "Success"
}
```
- **Response Fail (500)**:
```json
{
  "result": 500,
  "message": "Fail"
}
```

### 1.8 Update Post
- **Method**: `PUT`
- **URL**: `/post`
- **Content-Type**: `application/json`
- **Request Body**:
```json
{
  "id": 1,
  "title": "Updated Title",
  "content": "Updated content here"
}
```
- **Response Success (200)**:
```json
{
  "result": 200,
  "message": "Success"
}
```
- **Response Fail (500)**:
```json
{
  "result": 500,
  "message": "Fail"
}
```

### 1.9 Delete Post
- **Method**: `DELETE`
- **URL**: `/post?id={postId}`
- **Query Param**: `id` (Long) - Post ID to delete
- **Response Success (200)**:
```json
{
  "result": 200,
  "message": "Success"
}
```
- **Response Fail (500)**:
```json
{
  "result": 500,
  "message": "Fail"
}
```

---

## 2. COMMENT Endpoints

### 2.1 Get Comments by Post ID
- **Method**: `GET`
- **URL**: `/comments?post_id={postId}`
- **Query Param**: `post_id` (Long) - Post ID
- **Response Success (200)**:
```json
[
  {
    "id": 1,
    "postId": 1,
    "user": "commenter1",
    "comment": "Great post!",
    "regDate": "2026-04-28T00:00:00.000+00:00"
  },
  {
    "id": 2,
    "postId": 1,
    "user": "commenter2",
    "comment": "Thanks for sharing",
    "regDate": "2026-04-28T00:00:00.000+00:00"
  }
]
```

### 2.2 Get Single Comment
- **Method**: `GET`
- **URL**: `/comment?id={commentId}`
- **Query Param**: `id` (Long) - Comment ID
- **Response Success (200)**:
```json
{
  "id": 1,
  "postId": 1,
  "user": "commenter1",
  "comment": "Great post!",
  "regDate": "2026-04-28T00:00:00.000+00:00"
}
```

### 2.3 Create Comment
- **Method**: `POST`
- **URL**: `/comment`
- **Content-Type**: `application/json`
- **Request Body**:
```json
{
  "postId": 1,
  "user": "testuser",
  "comment": "This is my comment"
}
```
- **Response Success (200)**:
```json
{
  "result": 200,
  "message": "Success"
}
```
- **Response Fail (500)**:
```json
{
  "result": 500,
  "message": "Fail"
}
```

### 2.4 Delete Comment
- **Method**: `DELETE`
- **URL**: `/comment?id={commentId}`
- **Query Param**: `id` (Long) - Comment ID to delete
- **Response Success (200)**:
```json
{
  "result": 200,
  "message": "Success"
}
```
- **Response Fail (500)**:
```json
{
  "result": 500,
  "message": "Fail"
}
```

### 2.5 Search Comments
- **Method**: `GET`
- **URL**: `/comments/search?post_id={postId}&query={searchTerm}`
- **Query Params**:
  - `post_id` (Long) - Post ID
  - `query` (String) - Search term
- **Response**: Array of matching Comment objects
- **Example**: `/comments/search?post_id=1&query=great`

---

## 3. PAGE Endpoints (Thymeleaf Views)

### 3.1 Index Page
- **Method**: `GET`
- **URL**: `/page/index`
- **Response**: HTML Page (Thymeleaf template)

### 3.2 Detail Page
- **Method**: `GET`
- **URL**: `/page/detail/{id}`
- **Path Variable**: `id` (Long) - Post ID
- **Response**: HTML Page (Thymeleaf template)
- **Example**: `/page/detail/1`

---

## Summary Table for Testing

| No | Endpoint | Method | Params/Body | Expected Response |
|----|----------|--------|-------------|-------------------|
| 1 | `/post?id=1` | GET | Query: id | Post object or null |
| 2 | `/posts` | GET | - | Array of Posts |
| 3 | `/posts/updtdate/asc` | GET | - | Array of Posts (sorted) |
| 4 | `/posts/regdate/desc` | GET | - | Array of Posts (sorted) |
| 5 | `/posts/search/title?query=x` | GET | Query: query | Array of Posts |
| 6 | `/posts/search/content?query=x` | GET | Query: query | Array of Posts |
| 7 | `/post` | POST | Body: Post | Result (200/500) |
| 8 | `/post` | PUT | Body: Post | Result (200/500) |
| 9 | `/post?id=1` | DELETE | Query: id | Result (200/500) |
| 10 | `/comments?post_id=1` | GET | Query: post_id | Array of Comments |
| 11 | `/comment?id=1` | GET | Query: id | Comment object |
| 12 | `/comment` | POST | Body: Comment | Result (200/500) |
| 13 | `/comment?id=1` | DELETE | Query: id | Result (200/500) |
| 14 | `/comments/search?post_id=1&query=x` | GET | Query: post_id, query | Array of Comments |

---

## Test Scenarios for Functional Testing

### Positive Test Cases
1. Create post with valid data → Expect 200 Success
2. Get existing post → Expect post object
3. Update existing post → Expect 200 Success
4. Delete existing post → Expect 200 Success
5. Create comment on existing post → Expect 200 Success
6. Get comments by post_id → Expect array of comments

### Negative Test Cases
1. Get post with non-existent id → Expect null/empty
2. Update post with invalid id → Expect 500 Fail
3. Delete post with invalid id → Expect 500 Fail
4. Create comment with invalid postId → Expect 500 Fail
5. Search with no results → Expect empty array

---

## Entity Structures

### Post Entity
```json
{
  "id": 1,
  "user": "string",
  "title": "string",
  "content": "string",
  "regDate": "timestamp",
  "updtDate": "timestamp"
}
```

### Comment Entity
```json
{
  "id": 1,
  "postId": 1,
  "user": "string",
  "comment": "string",
  "regDate": "timestamp"
}
```

### Result Entity
```json
{
  "result": 200,
  "message": "Success"
}
```
