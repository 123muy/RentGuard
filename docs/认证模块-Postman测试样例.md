# RentGuard 璁よ瘉妯″潡 - Postman 娴嬭瘯鏍蜂緥

## 鐜鍙橀噺璁剧疆

鍦?Postman 涓垱寤轰竴涓?Environment锛屾坊鍔犱互涓嬪彉閲忥細

| 鍙橀噺鍚?| 鍒濆鍊?| 璇存槑 |
|--------|--------|------|
| `base_url` | `http://localhost:8888/api` | 鍚庣鎺ュ彛鍩虹璺緞 |
| `token` | 锛堢櫥褰曞悗鑷姩濉厖锛?| JWT Token |

---

## 鎺ュ彛娴嬭瘯娓呭崟

### 1. 鐢ㄦ埛娉ㄥ唽

```
POST {{base_url}}/auth/register
Content-Type: application/json
```

**璇锋眰浣擄細**
```json
{
  "username": "zhangsan",
  "password": "123456",
  "confirmPassword": "123456",
  "nickname": "寮犱笁",
  "phone": "13800138001",
  "email": "zhangsan@example.com"
}
```

**棰勬湡鎴愬姛鍝嶅簲 (200)锛?*
```json
{
  "code": 200,
  "message": "娉ㄥ唽鎴愬姛",
  "data": {
    "id": 1765432109876543210,
    "username": "zhangsan",
    "nickname": "寮犱笁",
    "phone": "13800138001",
    "email": "zhangsan@example.com",
    "avatar": null,
    "status": 1,
    "lastLoginTime": null,
    "createTime": "2026-06-14 12:00:00"
  }
}
```

**棰勬湡澶辫触鍝嶅簲 - 鐢ㄦ埛鍚嶅凡瀛樺湪 (400)锛?*
```json
{
  "code": 400,
  "message": "鐢ㄦ埛鍚嶅凡瀛樺湪锛岃鏇存崲鐢ㄦ埛鍚?,
  "data": null
}
```

**棰勬湡澶辫触鍝嶅簲 - 瀵嗙爜涓嶄竴鑷?(400)锛?*
```json
{
  "code": 400,
  "message": "涓ゆ杈撳叆鐨勫瘑鐮佷笉涓€鑷?,
  "data": null
}
```

---

### 2. 鐢ㄦ埛鐧诲綍

```
POST {{base_url}}/auth/login
Content-Type: application/json
```

**璇锋眰浣擄細**
```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

**棰勬湡鎴愬姛鍝嶅簲 (200)锛?*
```json
{
  "code": 200,
  "message": "鐧诲綍鎴愬姛",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjE3NjU0MzIxMDk4NzY1NDMyMTAsInN1YiI6InpoYW5nc2FuIiwiaWF0IjoxNzE4MzUyMDAwLCJleHAiOjE3MTgzNTkyMDB9.xxx",
    "user": {
      "id": 1765432109876543210,
      "username": "zhangsan",
      "nickname": "寮犱笁",
      "phone": "13800138001",
      "email": "zhangsan@example.com",
      "avatar": null,
      "status": 1,
      "lastLoginTime": "2026-06-14 12:00:00",
      "createTime": "2026-06-14 12:00:00"
    }
  }
}
```

**Postman 鑴氭湰锛圱ests 鏍囩椤碉紝鑷姩淇濆瓨 Token 鍒扮幆澧冨彉閲忥級锛?*
```javascript
if (pm.response.code === 200) {
    const jsonData = pm.response.json();
    if (jsonData.code === 200 && jsonData.data && jsonData.data.token) {
        pm.environment.set("token", jsonData.data.token);
        console.log("Token 宸茶嚜鍔ㄤ繚瀛樺埌鐜鍙橀噺");
    }
}
```

**棰勬湡澶辫触鍝嶅簲 - 瀵嗙爜閿欒 (400)锛?*
```json
{
  "code": 400,
  "message": "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒",
  "data": null
}
```

**棰勬湡澶辫触鍝嶅簲 - 璐﹀彿绂佺敤 (403)锛?*
```json
{
  "code": 403,
  "message": "璐﹀彿宸茶绂佺敤锛岃鑱旂郴绠＄悊鍛?,
  "data": null
}
```

---

### 3. 鑾峰彇褰撳墠鐢ㄦ埛淇℃伅

```
GET {{base_url}}/auth/me
Authorization: Bearer {{token}}
```

**棰勬湡鎴愬姛鍝嶅簲 (200)锛?*
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1765432109876543210,
    "username": "zhangsan",
    "nickname": "寮犱笁",
    "phone": "13800138001",
    "email": "zhangsan@example.com",
    "avatar": null,
    "status": 1,
    "lastLoginTime": "2026-06-14 12:00:00",
    "createTime": "2026-06-14 12:00:00"
  }
}
```

**棰勬湡澶辫触鍝嶅簲 - Token鏃犳晥/杩囨湡 (401)锛?*
```json
{
  "code": 401,
  "message": "鏈櫥褰曟垨Token宸茶繃鏈燂紝璇烽噸鏂扮櫥褰?,
  "data": null
}
```

---

### 4. 淇敼瀵嗙爜

```
PUT {{base_url}}/auth/password
Content-Type: application/json
Authorization: Bearer {{token}}
```

**璇锋眰浣擄細**
```json
{
  "oldPassword": "123456",
  "newPassword": "654321",
  "confirmNewPassword": "654321"
}
```

**棰勬湡鎴愬姛鍝嶅簲 (200)锛?*
```json
{
  "code": 200,
  "message": "瀵嗙爜淇敼鎴愬姛锛岃閲嶆柊鐧诲綍",
  "data": null
}
```

**棰勬湡澶辫触鍝嶅簲 - 鏃у瘑鐮侀敊璇?(400)锛?*
```json
{
  "code": 400,
  "message": "鏃у瘑鐮侀敊璇?,
  "data": null
}
```

**棰勬湡澶辫触鍝嶅簲 - 鏂板瘑鐮佷笉涓€鑷?(400)锛?*
```json
{
  "code": 400,
  "message": "涓ゆ杈撳叆鐨勬柊瀵嗙爜涓嶄竴鑷?,
  "data": null
}
```

---

### 5. 閫€鍑虹櫥褰?
```
POST {{base_url}}/auth/logout
Authorization: Bearer {{token}}
```

**棰勬湡鎴愬姛鍝嶅簲 (200)锛?*
```json
{
  "code": 200,
  "message": "閫€鍑烘垚鍔?,
  "data": null
}
```

**Postman 鑴氭湰锛圱ests 鏍囩椤碉紝娓呴櫎鐜鍙橀噺 Token锛夛細**
```javascript
if (pm.response.code === 200) {
    pm.environment.unset("token");
    console.log("Token 宸蹭粠鐜鍙橀噺涓竻闄?);
}
```

---

## Postman Collection Runner 娴嬭瘯娴佺▼

鎸変互涓嬮『搴忔墽琛岋紝鍙獙璇佸畬鏁磋璇佹祦绋嬶細

| 姝ラ | 鎺ュ彛 | 棰勬湡缁撴灉 |
|------|------|----------|
| 1 | POST /auth/register | 娉ㄥ唽鎴愬姛锛岃繑鍥炵敤鎴蜂俊鎭?|
| 2 | POST /auth/register锛堥噸澶嶇敤鎴峰悕锛墊 杩斿洖 400 "鐢ㄦ埛鍚嶅凡瀛樺湪" |
| 3 | POST /auth/login | 鐧诲綍鎴愬姛锛岃繑鍥?Token |
| 4 | GET /auth/me | 杩斿洖褰撳墠鐢ㄦ埛淇℃伅 |
| 5 | PUT /auth/password | 淇敼瀵嗙爜鎴愬姛 |
| 6 | POST /auth/login锛堟棫瀵嗙爜锛墊 杩斿洖 400 "鐢ㄦ埛鍚嶆垨瀵嗙爜閿欒" |
| 7 | POST /auth/login锛堟柊瀵嗙爜锛墊 鐧诲綍鎴愬姛锛岃繑鍥炴柊 Token |
| 8 | POST /auth/logout | 閫€鍑烘垚鍔?|
| 9 | GET /auth/me锛堥€€鍑哄悗锛墊 杩斿洖 401 "鏈櫥褰? |

---

## Redis 缂撳瓨楠岃瘉

鐧诲綍鎴愬姛鍚庯紝鍙€氳繃 Redis CLI 楠岃瘉缂撳瓨锛?
```bash
# 鏌ョ湅鐧诲綍鐢ㄦ埛缂撳瓨
redis-cli KEYS "user:login:*"

# 鏌ョ湅鍏蜂綋鐢ㄦ埛缂撳瓨鍐呭
redis-cli GET "user:login:1765432109876543210"

# 鏌ョ湅缂撳瓨鍓╀綑鏃堕棿锛堢锛?redis-cli TTL "user:login:1765432109876543210"
```

閫€鍑虹櫥褰曞悗锛岀紦瀛樺簲琚竻闄わ細

```bash
redis-cli GET "user:login:1765432109876543210"
# 搴旇繑鍥?(nil)
```
