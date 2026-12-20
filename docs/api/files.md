# 文件上传与私有文件访问

[接口目录与通用约定](README.md) · [OpenAPI](openapi.yaml)

公开媒体与私有凭证分开授权。上传返回的 fileUrl 可保存到业务字段，私有文件每次读取时校验登录身份和业务归属。文件大小、类型上限和存储服务待接入时确定。

| 接口 | Method | Path | 访问范围 |
| --- | --- | --- | --- |
| [上传文件](#上传文件) | POST | `/api/v1/files` | 三端登录账号 |
| [私有文件访问](#私有文件访问) | GET | `/api/v1/files/{fileId}` | 三端登录账号 |

## 上传文件

### 1. 基本信息

- **Path 请求地址** `/api/v1/files`
- **Method 请求类型** `POST` · `multipart/form-data`
- **接口描述** 按用途校验文件内容、类型、大小和权限，返回可持久化访问地址。认证材料及售后凭证走私有访问。
- **访问权限** 三端登录账号

### 2. 请求参数

表单分项绑定为 `MultipartFile file` 和 `String purpose`。

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `file` | Form | `file` | 是 | 待上传的文件内容 |
| `purpose` | Form | `string` | 是 | 文件用途，avatar 头像，work 作品，inheritor 传承人，activity 活动，course 课程，product 商品，credential 认证，after-sale 售后 |

上传认证材料时，表单填写 `purpose=credential`，文件内容放在 `file` 分项。

### 3. 返回参数

成功响应 `Result<FileUploadVO>`。

| 返回名称 | 类型 | 是否必须 | 可为 null | 说明 |
| --- | --- | --- | --- | --- |
| `code` | `integer` | 是 | 否 | 成功为 1 |
| `msg` | `string` | 是 | 是 | 提示信息，成功时默认 null |
| `data` | [`FileUploadVO`](../../cultural_heritage/pojo/src/main/java/com/culturalheritage/vo/FileUploadVO.java) | 是 | 否 | 文件上传结果 |
| `data.fileUrl` | `string` | 是 | 否 | 持久访问地址，私有文件返回需鉴权的下载路径，最多 512 个字符 |
| `data.visibility` | `string` | 是 | 否 | 访问范围，public 公开，private 需鉴权 |
| `data.fileId` | `string` | 是 | 否 | 文件存储标识 |

成功示例

```json
{
  "code": 1,
  "msg": null,
  "data": {
    "fileId": "7201",
    "fileUrl": "/api/v1/files/7201",
    "visibility": "private"
  }
}
```

## 私有文件访问

### 1. 基本信息

- **Path 请求地址** `/api/v1/files/{fileId}`
- **Method 请求类型** `GET`
- **接口描述** 凭登录身份和文件标识读取私有内容，按关联的入驻申请或售后订单校验访问权限。
- **访问权限** 三端登录账号

### 2. 请求参数

| 请求名称 | 位置 | 类型 | 是否必须 | 说明与约束 |
| --- | --- | --- | --- | --- |
| `Authorization` | Header | `string` | 是 | `Bearer <JWT>` |
| `fileId` | Path | `string` | 是 | 文件存储标识 |

### 3. 返回参数

HTTP 200 返回文件流。文件开始传输前的鉴权或资源错误使用 [统一错误响应](README.md#失败响应)。

| 返回名称 | 位置 | 类型 | 是否必须 | 说明 |
| --- | --- | --- | --- | --- |
| `Content-Type` | Header | `string` | 是 | `application/octet-stream` |
| 文件内容 | Body | `binary` | 是 | 文件原始字节流 |
