# 哔哩哔哩追番列表获取工具

这是一个 Java 应用程序，用于从哔哩哔哩 API 获取用户的追番列表并保存为 JSON 文件。

## 功能特性

- ✅ **完整实现**原 Node.js 项目 `hexo-bilibili-bangumi` 中哔哩哔哩数据源的所有功能
- ✅ 获取用户的追番列表（想看、在看、已看三种状态）
- ✅ 支持番剧和追剧两种类型
- ✅ 自动分页获取所有数据
- ✅ 支持 WebP 格式图片
- ✅ 支持图片镜像地址
- ✅ 支持通过 SESSDATA 获取观看进度
- ✅ 支持合并额外数据（pagination + extraOrder）
- ✅ 智能类型名称规范化（支持 `bangumi`, `bangumis`, `cinema` 等输入）
- ✅ 支持进度显示（showProgress）
- ✅ 保存为格式化的 JSON 文件
- ✅ 自动重试机制

## 编译

使用 Maven 编译项目：

```bash
cd bilibili
mvn clean package
```

编译完成后，会在 `target` 目录下生成 JAR 文件。

## 使用方法

### 在主函数中直接配置并调用

打开 `BilibiliBangumiApplication.java` 文件，在 `main` 函数中直接修改配置参数：

```java
public static void main(String[] args) {
    // ========== 配置参数（根据实际情况修改）==========
    
    // 必填参数
    String vmid = "12345678";  // 用户ID
    
    // 类型配置：bangumi=番剧, cinema=追剧
    String type = "bangumi";  // 支持 "bangumi", "bangumis", "cinema" 等
    
    // 输出文件路径
    String outputPath = "bangumis.json";  // 或 "cinemas.json"
    
    // 可选参数
    boolean useWebp = true;  // 是否使用WebP格式图片
    String coverMirror = "";  // 图片镜像地址前缀
    String sessdata = "";  // SESSDATA（可选，用于获取观看进度）
    boolean showProgress = true;  // 是否显示进度日志
    String sourceDir = "";  // 源目录路径（用于读取额外数据文件）
    boolean pagination = false;  // 是否启用分页优化（合并额外数据）
    Integer extraOrder = null;  // 额外数据顺序（1=额外数据在前，其他=额外数据在后）
    
    // ... 代码会自动调用并保存JSON文件
}
```

### 配置参数说明

| 参数 | 类型 | 说明 | 必填 | 默认值 |
|------|------|------|------|--------|
| `vmid` | String | 哔哩哔哩用户ID | 是 | - |
| `type` | String | 类型：`bangumi`=番剧，`cinema`=追剧（支持 `bangumi`, `bangumis`, `cinema` 等，会自动规范化） | 否 | `bangumi` |
| `outputPath` | String | 输出文件路径 | 否 | `bangumis.json` |
| `useWebp` | boolean | 是否使用WebP格式图片 | 否 | `true` |
| `coverMirror` | String | 图片镜像地址前缀 | 否 | `""` |
| `sessdata` | String | SESSDATA（用于获取观看进度） | 否 | `""` |
| `showProgress` | boolean | 是否显示进度日志 | 否 | `true` |
| `sourceDir` | String | 源目录路径（用于读取额外数据文件） | 否 | `""` |
| `pagination` | boolean | 是否启用分页优化（合并额外数据） | 否 | `false` |
| `extraOrder` | Integer | 额外数据顺序：`1`=额外数据在前，`null`或其他=额外数据在后 | 否 | `null` |

### 使用示例

1. **获取番剧列表（基本用法）**
   ```java
   String vmid = "12345678";
   String type = "bangumi";  // 或 "bangumis"，会自动规范化
   String outputPath = "bangumis.json";
   ```

2. **获取追剧列表**
   ```java
   String vmid = "12345678";
   String type = "cinema";
   String outputPath = "cinemas.json";
   ```

3. **获取观看进度（需要 SESSDATA）**
   ```java
   String vmid = "12345678";
   String sessdata = "YOUR_SESSDATA_VALUE";
   ```

4. **使用图片镜像**
   ```java
   String coverMirror = "https://images.weserv.nl/?url=";
   ```

5. **合并额外数据（从文件读取并合并）**
   ```java
   String sourceDir = ".";  // 源目录，会查找 ./_data/extra_bangumis.json 或 ./extra_bangumis.json
   boolean pagination = true;  // 启用分页优化（合并额外数据）
   Integer extraOrder = 1;  // 1=额外数据在前，null=额外数据在后
   ```

6. **不使用 WebP 格式**
   ```java
   boolean useWebp = false;
   ```

## 功能对照（与原 Node.js 项目）

本项目完全实现了原 Node.js 项目 `hexo-bilibili-bangumi` 中哔哩哔哩数据源的所有功能：

| 原项目参数 | Java 实现 | 说明 |
|-----------|----------|------|
| `vmid` | `vmid` | 用户ID |
| `type` | `type` | 类型（bangumi/cinema） |
| `useWebp` | `useWebp` | 是否使用WebP格式图片 |
| `coverMirror` | `coverMirror` | 图片镜像地址前缀 |
| `SESSDATA` | `sessdata` | 会话数据（获取观看进度） |
| `showProgress` | `showProgress` | 是否显示进度条/日志 |
| `sourceDir` | `sourceDir` | 源目录路径 |
| `pagination` | `pagination` | 是否启用分页优化 |
| `extraOrder` | `extraOrder` | 额外数据顺序 |

## 如何获取用户 ID (vmid)

1. 登录 [哔哩哔哩](https://www.bilibili.com/)
2. 访问 [个人空间](https://space.bilibili.com/)
3. 网址最后的数字即为 UID
4. **注意：** 需要将追番列表设为公开

## 如何获取 SESSDATA（可选）

SESSDATA 用于获取观看进度，获取方法：

1. 登录哔哩哔哩网站
2. 打开浏览器开发者工具（F12）
3. 在 Application/存储 → Cookies 中找到 `SESSDATA`
4. 复制 `SESSDATA` 的值

## 额外数据文件格式

如果需要合并额外数据，请创建 `extra_bangumis.json` 或 `extra_cinemas.json` 文件。

### 文件位置

程序会按以下顺序查找额外数据文件：
1. `sourceDir/_data/extra_bangumis.json`（推荐，符合原项目结构）
2. `sourceDir/extra_bangumis.json`（根目录）

### 文件格式

额外数据文件使用 `wantWatchExtra`、`watchingExtra`、`watchedExtra` 字段名：

```json
{
  "wantWatchExtra": [
    {
      "title": "番剧标题",
      "type": "番剧",
      "area": "日本",
      "cover": "封面图片链接",
      "totalCount": "全12话",
      "id": 1234567890,
      "follow": "10.5 万",
      "view": "1000.5 万",
      "danmaku": "50.2 万",
      "coin": "10.5 万",
      "score": "9.5",
      "des": "番剧简介...",
      "progress": null,
      "epStatus": null,
      "newEp": 12
    }
  ],
  "watchingExtra": [
    {
      "title": "大猫",
      "type": "纪录片",
      "area": "英国",
      "cover": "https://i0.hdslb.com/bfs/bangumi/image/...",
      "totalCount": "全12话",
      "id": 0,
      "follow": "38.3万",
      "view": "1409.2万",
      "danmaku": "6.4万",
      "coin": "5.1万",
      "score": "9.9",
      "des": "一个家族，40种不同面孔！...",
      "progress": null,
      "epStatus": null,
      "newEp": 12
    }
  ],
  "watchedExtra": []
}
```

### 额外数据合并顺序

- `extraOrder = 1`：额外数据会显示在对应列表的最前面
- `extraOrder = null` 或其他值：额外数据会追加到对应列表的最后面

## 输出 JSON 格式

输出的 JSON 文件格式如下：

```json
{
  "wantWatch": [
    {
      "title": "番剧标题",
      "type": "番剧",
      "area": "日本",
      "cover": "封面图片链接",
      "totalCount": "全12话",
      "id": 1234567890,
      "follow": "10.5 万",
      "view": "1000.5 万",
      "danmaku": "50.2 万",
      "coin": "10.5 万",
      "score": "9.5",
      "des": "番剧简介...",
      "progress": null,
      "epStatus": null,
      "newEp": 12
    }
  ],
  "watching": [...],
  "watched": [...]
}
```

### 字段说明

| 字段 | 说明 |
|------|------|
| `wantWatch` | 想看列表 |
| `watching` | 在看列表 |
| `watched` | 看过列表 |
| `title` | 番剧标题 |
| `type` | 类型（番剧/追剧） |
| `area` | 地区 |
| `cover` | 封面图片链接 |
| `totalCount` | 总集数（格式化） |
| `id` | 媒体ID |
| `follow` | 追番数（格式化） |
| `view` | 播放量（格式化） |
| `danmaku` | 弹幕数（格式化） |
| `coin` | 投币数（格式化） |
| `score` | 评分 |
| `des` | 简介 |
| `progress` | 观看进度百分比（需要 SESSDATA） |
| `epStatus` | 已观看集数（需要 SESSDATA） |
| `newEp` | 最新集数 |

## 项目结构

```
bilibili/
├── src/
│   └── main/
│       └── java/
│           └── moe/
│               └── mikser/
│                   └── bilibili_api/
│                       ├── BilibiliBangumiApplication.java  # 主应用类
│                       ├── model/                            # 数据模型
│                       │   ├── Bangumi.java                 # 单个追番数据模型
│                       │   ├── BangumiList.java             # 追番列表模型
│                       │   ├── ExtraBangumiList.java        # 额外数据模型
│                       │   └── BilibiliApiResponse.java     # API响应模型
│                       ├── service/                          # 服务类
│                       │   └── BilibiliApiService.java      # 数据获取服务
│                       └── util/                             # 工具类
│                           └── JsonFileUtil.java            # JSON文件工具
├── pom.xml
└── README.md
```

## 依赖

- Java 11+
- OkHttp 4.12.0 - HTTP 客户端
- Gson 2.10.1 - JSON 处理
- SLF4J 1.7.36 - 日志框架

## 许可证

本项目基于原 Node.js 项目 [hexo-bilibili-bangumi](https://github.com/HCLonely/hexo-bilibili-bangumi) 的 Java 重写版本。

