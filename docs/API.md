# 山海旅游交流平台 API 文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **数据格式**: JSON
- **字符编码**: UTF-8

## 通用响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

状态码说明：
- `200`: 成功
- `400`: 参数错误
- `401`: 未授权
- `403`: 无权限
- `500`: 服务器错误

---

## 1. 认证模块 (Auth)

### 1.1 用户注册

**接口**: `POST /auth/register`

**请求参数**:
```json
{
  "username": "user001",
  "password": "password123",
  "nickname": "旅行者",
  "email": "user@example.com",
  "phone": "13800138000"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "user001",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

### 1.2 用户登录

**接口**: `POST /auth/login`

**请求参数**:
```json
{
  "username": "user001",
  "password": "password123"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "username": "user001",
    "nickname": "旅行者",
    "roleId": 3,
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

### 1.3 获取当前用户信息

**接口**: `GET /auth/me`

**请求头**:
```
Authorization: Bearer {token}
```

---

## 2. 景点模块 (Attraction)

### 2.1 获取景点列表

**接口**: `GET /attractions`

**查询参数**:
- `current`: 页码，默认1
- `size`: 每页数量，默认10
- `keyword`: 关键词搜索
- `province`: 省份
- `city`: 城市
- `category`: 分类
- `level`: 等级

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "name": "黄山风景区",
        "description": "天下第一奇山",
        "province": "安徽省",
        "city": "黄山市",
        "category": "自然风光",
        "level": "5A",
        "ticketPrice": 190.00,
        "rating": 4.8,
        "viewCount": 12345
      }
    ],
    "total": 100,
    "current": 1,
    "size": 10
  }
}
```

### 2.2 获取景点详情

**接口**: `GET /attractions/{id}`

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "黄山风景区",
    "description": "天下第一奇山，以奇松、怪石、云海、温泉著称",
    "province": "安徽省",
    "city": "黄山市",
    "district": "黄山区",
    "address": "黄山市黄山区汤口镇",
    "longitude": 118.1543,
    "latitude": 30.1344,
    "category": "自然风光",
    "level": "5A",
    "ticketPrice": 190.00,
    "openingHours": "06:30-16:30",
    "contactPhone": "0559-5561111",
    "images": ["url1", "url2"],
    "tags": "世界遗产,5A景区,自然风光",
    "viewCount": 12345,
    "likeCount": 567,
    "collectionCount": 890,
    "commentCount": 234,
    "rating": 4.8
  }
}
```

---

## 3. 社区模块 (Community)

### 3.1 获取帖子列表

**接口**: `GET /posts`

**查询参数**:
- `current`: 页码
- `size`: 每页数量
- `type`: 帖子类型 (1-游记, 2-攻略, 3-问答, 4-话题)
- `attractionId`: 景点ID

### 3.2 发布帖子

**接口**: `POST /posts`

**请求参数**:
```json
{
  "title": "黄山三日游攻略",
  "content": "详细的游记内容...",
  "type": 1,
  "attractionId": 1,
  "images": ["url1", "url2"],
  "tags": "攻略,黄山,三日游"
}
```

### 3.3 评论帖子

**接口**: `POST /comments`

**请求参数**:
```json
{
  "targetType": 1,
  "targetId": 1,
  "content": "写得很详细，感谢分享！",
  "parentId": 0,
  "replyToUserId": null
}
```

---

## 4. 收藏与历史模块

### 4.1 添加收藏

**接口**: `POST /collections`

**请求参数**:
```json
{
  "targetType": 2,
  "targetId": 1,
  "folderName": "想去的地方"
}
```

### 4.2 获取收藏列表

**接口**: `GET /collections`

**查询参数**:
- `current`: 页码
- `size`: 每页数量
- `targetType`: 目标类型
- `folderName`: 收藏夹名称

### 4.3 获取浏览历史

**接口**: `GET /history`

**查询参数**:
- `current`: 页码
- `size`: 每页数量
- `targetType`: 目标类型

---

## 5. 推荐模块 (Recommend)

### 5.1 获取个性化推荐

**接口**: `GET /recommend/personalized`

**查询参数**:
- `limit`: 推荐数量，默认10

**响应示例**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "黄山风景区",
      "category": "自然风光",
      "rating": 4.8,
      "recommendScore": 0.85,
      "reason": "基于浏览历史"
    }
  ]
}
```

### 5.2 获取相似景点推荐

**接口**: `GET /recommend/similar/{attractionId}`

**查询参数**:
- `limit`: 推荐数量，默认6

---

## 6. 管理员模块 (Admin)

> 需要管理员权限 (roleId=1)

### 6.1 用户管理

**获取用户列表**: `GET /admin/users`

**查询参数**:
- `current`: 页码
- `size`: 每页数量
- `keyword`: 关键词
- `status`: 状态 (0-禁用, 1-正常)
- `roleId`: 角色ID

**更新用户状态**: `PUT /admin/users/{userId}/status?status={0|1}`

### 6.2 景点审核

**获取待审核景点**: `GET /admin/attractions/pending`

**审核景点**: `POST /admin/attractions/{attractionId}/audit`

**请求参数**:
```json
{
  "status": 1,
  "remark": "审核通过"
}
```

### 6.3 帖子审核

**获取待审核帖子**: `GET /admin/posts/pending`

**审核帖子**: `POST /admin/posts/{postId}/audit`

### 6.4 数据统计

**系统统计**: `GET /admin/statistics/system`

**用户统计**: `GET /admin/statistics/users`

**景点统计**: `GET /admin/statistics/attractions`

**帖子统计**: `GET /admin/statistics/posts`

**访问趋势**: `GET /admin/statistics/visit-trend?days=7`

### 6.5 分类管理

**获取分类列表**: `GET /admin/categories`

**创建分类**: `POST /admin/categories`

**更新分类**: `PUT /admin/categories/{categoryId}`

**删除分类**: `DELETE /admin/categories/{categoryId}`

---

## 7. 景区负责人模块 (Manager)

> 需要景区负责人权限 (roleId=2)

### 7.1 景点管理

**获取我的景点**: `GET /manager/attractions`

**创建景点**: `POST /manager/attractions`

**更新景点**: `PUT /manager/attractions/{attractionId}`

**删除景点**: `DELETE /manager/attractions/{attractionId}`

**提交审核**: `POST /manager/attractions/{attractionId}/submit`

### 7.2 评论管理

**获取景点评论**: `GET /manager/comments`

**删除评论**: `DELETE /manager/comments/{commentId}`

**回复评论**: `POST /manager/comments/{commentId}/reply?content={content}`

### 7.3 话题活动

**发布话题**: `POST /manager/topics`

**获取我的话题**: `GET /manager/topics`

**更新话题**: `PUT /manager/topics/{topicId}`

**删除话题**: `DELETE /manager/topics/{topicId}`

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或token失效 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 认证说明

除了登录、注册等公开接口外，其他接口都需要在请求头中携带 JWT Token：

```
Authorization: Bearer {token}
```

Token 在登录成功后返回，有效期为 7 天。
