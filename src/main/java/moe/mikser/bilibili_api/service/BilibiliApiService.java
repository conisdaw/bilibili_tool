package moe.mikser.bilibili_api.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import moe.mikser.bilibili_api.model.Bangumi;
import moe.mikser.bilibili_api.model.BangumiList;
import moe.mikser.bilibili_api.model.BilibiliApiResponse;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 哔哩哔哩 API 服务类
 * 负责从 B 站 API 获取用户的追番列表数据
 */
public class BilibiliApiService {
    private static final Logger logger = LoggerFactory.getLogger(BilibiliApiService.class);
    private static final String BASE_URL = "https://api.bilibili.com/x/space/bangumi/follow/list";
    private static final int PAGE_SIZE = 30;
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;
    private static final int TEN_THOUSAND = 10000;
    private static final int HUNDRED_MILLION = 100000000;

    private final OkHttpClient httpClient;
    private final Gson gson;

    public BilibiliApiService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new GsonBuilder().create();
    }

    /**
     * 获取追番列表数据
     *
     * @param vmid        用户ID
     * @param type        类型（bangumi=番剧, cinema=追剧）
     * @param useWebp     是否使用WebP格式图片
     * @param coverMirror 图片镜像地址前缀
     * @param sessdata    会话数据（可选，用于获取观看进度）
     * @param showProgress 是否显示进度（日志输出）
     * @param sourceDir   源目录路径（用于读取额外数据）
     * @param pagination  是否启用分页优化（合并额外数据）
     * @param extraOrder  额外数据顺序（1=额外数据在前，其他=额外数据在后）
     * @return 追番列表数据
     */
    public BangumiList getBangumiList(String vmid, String type, boolean useWebp, 
                                       String coverMirror, String sessdata,
                                       boolean showProgress, String sourceDir,
                                       boolean pagination, Integer extraOrder) {
        // 规范化类型名称，确保正确处理
        String normalizedType = normalizeType(type);
        int typeNum = "cinema".equals(normalizedType) ? 2 : 1;
        String typeText = typeNum == 1 ? "番剧" : "追剧";
        logger.info("开始获取哔哩哔哩{}数据，请稍候...", typeText);
        long startTime = System.currentTimeMillis();

        BangumiList bangumiList = new BangumiList();

        // 获取三种状态的数据：1=想看，2=在看，3=已看
        bangumiList.setWantWatch(getDataByStatus(vmid, 1, typeNum, useWebp, 
                                                   coverMirror, sessdata, showProgress));
        bangumiList.setWatching(getDataByStatus(vmid, 2, typeNum, useWebp, 
                                                  coverMirror, sessdata, showProgress));
        bangumiList.setWatched(getDataByStatus(vmid, 3, typeNum, useWebp, 
                                                coverMirror, sessdata, showProgress));

        long endTime = System.currentTimeMillis();
        int totalCount = bangumiList.getWantWatch().size() + 
                        bangumiList.getWatching().size() + 
                        bangumiList.getWatched().size();
        logger.info("已加载 {} 条{}数据，耗时 {} ms", totalCount, typeText, (endTime - startTime));

        // 如果启用了分页优化，合并额外数据（使用原始 type 以便正确查找文件）
        if (pagination && sourceDir != null && !sourceDir.isEmpty()) {
            bangumiList = mergeExtraData(bangumiList, type, sourceDir, extraOrder);
        }

        return bangumiList;
    }

    /**
     * 规范化类型名称，确保路径构造正确
     * @param type 原始类型（可能包含 "bangumis", "bangumi", "cinema" 等）
     * @return 规范化后的类型名称（"bangumi" 或 "cinema"）
     */
    private String normalizeType(String type) {
        if (type == null || type.isEmpty()) {
            return "bangumi";
        }
        // 移除末尾的 "s"（如果有）
        String normalized = type.toLowerCase().replaceAll("s$", "");
        // 确保是 bangumi 或 cinema
        if ("cinema".equals(normalized)) {
            return "cinema";
        }
        return "bangumi";
    }

    /**
     * 合并额外数据
     *
     * @param original   原始数据
     * @param type       类型（bangumi/cinema/bangumis等，会自动规范化）
     * @param sourceDir  源目录路径
     * @param extraOrder 合并顺序（1=额外数据在前，其他=额外数据在后）
     * @return 合并后的数据
     */
    private BangumiList mergeExtraData(BangumiList original, String type, 
                                       String sourceDir, Integer extraOrder) {
        BangumiList result = new BangumiList();
        result.setWantWatch(new ArrayList<>(original.getWantWatch()));
        result.setWatching(new ArrayList<>(original.getWatching()));
        result.setWatched(new ArrayList<>(original.getWatched()));

        // 规范化类型名称，确保文件名正确
        String normalizedType = normalizeType(type);
        String fileName = "extra_" + normalizedType + "s.json";  // extra_bangumis.json 或 extra_cinemas.json

        // 尝试多个路径：先尝试 _data 目录，再尝试根目录
        java.nio.file.Path extraPath = null;
        
        // 路径1: sourceDir/_data/extra_{type}s.json
        java.nio.file.Path extraPath1 = java.nio.file.Paths.get(sourceDir, "_data", fileName);
        // 路径2: sourceDir/extra_{type}s.json（根目录）
        java.nio.file.Path extraPath2 = java.nio.file.Paths.get(sourceDir, fileName);
        
        if (java.nio.file.Files.exists(extraPath1)) {
            extraPath = extraPath1;
        } else if (java.nio.file.Files.exists(extraPath2)) {
            extraPath = extraPath2;
        }
        
        try {
            if (extraPath != null && java.nio.file.Files.exists(extraPath)) {
                String json = new String(java.nio.file.Files.readAllBytes(extraPath));
                
                // 尝试使用 ExtraBangumiList 格式解析（支持 wantWatchExtra, watchingExtra, watchedExtra）
                moe.mikser.bilibili_api.model.ExtraBangumiList extraData = 
                    gson.fromJson(json, moe.mikser.bilibili_api.model.ExtraBangumiList.class);
                
                if (extraData != null) {
                    List<Bangumi> wantWatchExtra = extraData.getWantWatchExtra();
                    List<Bangumi> watchingExtra = extraData.getWatchingExtra();
                    List<Bangumi> watchedExtra = extraData.getWatchedExtra();
                    
                    // 合并三类数据
                    if (extraOrder != null && extraOrder == 1) {
                        // 额外数据在前
                        if (wantWatchExtra != null && !wantWatchExtra.isEmpty()) {
                            List<Bangumi> merged = new ArrayList<>(wantWatchExtra);
                            merged.addAll(result.getWantWatch());
                            result.setWantWatch(merged);
                        }
                        if (watchingExtra != null && !watchingExtra.isEmpty()) {
                            List<Bangumi> merged = new ArrayList<>(watchingExtra);
                            merged.addAll(result.getWatching());
                            result.setWatching(merged);
                        }
                        if (watchedExtra != null && !watchedExtra.isEmpty()) {
                            List<Bangumi> merged = new ArrayList<>(watchedExtra);
                            merged.addAll(result.getWatched());
                            result.setWatched(merged);
                        }
                    } else {
                        // 额外数据在后
                        if (wantWatchExtra != null && !wantWatchExtra.isEmpty()) {
                            result.getWantWatch().addAll(wantWatchExtra);
                        }
                        if (watchingExtra != null && !watchingExtra.isEmpty()) {
                            result.getWatching().addAll(watchingExtra);
                        }
                        if (watchedExtra != null && !watchedExtra.isEmpty()) {
                            result.getWatched().addAll(watchedExtra);
                        }
                    }
                    logger.info("已合并额外数据文件: {} (找到 {} 条额外数据)", 
                               extraPath, 
                               (wantWatchExtra != null ? wantWatchExtra.size() : 0) +
                               (watchingExtra != null ? watchingExtra.size() : 0) +
                               (watchedExtra != null ? watchedExtra.size() : 0));
                }
            } else {
                logger.warn("额外数据文件不存在，尝试路径: {} 或 {}", extraPath1, extraPath2);
            }
        } catch (Exception e) {
            logger.error("合并额外数据失败: {}", extraPath != null ? extraPath : "路径未找到", e);
        }

        return result;
    }

    /**
     * 根据状态获取数据
     *
     * @param vmid       用户ID
     * @param status     状态（1=想看，2=在看，3=已看）
     * @param type       类型（1=番剧，2=追剧）
     * @param useWebp    是否使用WebP格式
     * @param coverMirror 图片镜像地址前缀
     * @param sessdata   会话数据
     * @param showProgress 是否显示进度日志
     * @return 追番列表
     */
    private List<Bangumi> getDataByStatus(String vmid, int status, int type, 
                                          boolean useWebp, String coverMirror, 
                                          String sessdata, boolean showProgress) {
        List<Bangumi> result = new ArrayList<>();

        try {
            // 获取总页数
            int totalPages = getTotalPages(vmid, status, type);
            if (totalPages <= 0) {
                logger.warn("获取 {} 状态数据失败", getStatusText(status));
                return result;
            }

            if (showProgress) {
                logger.info("正在获取 {} {} 数据，共 {} 页", 
                           getStatusText(status), type == 1 ? "番剧" : "追剧", totalPages - 1);
            }

            // 分页获取数据
            for (int page = 1; page < totalPages; page++) {
                List<Bangumi> pageData = getPageData(vmid, status, type, page, 
                                                      useWebp, coverMirror, sessdata);
                result.addAll(pageData);
            }

        } catch (Exception e) {
            logger.error("获取 {} 状态数据时出错", getStatusText(status), e);
        }

        return result;
    }

    /**
     * 获取总页数
     */
    private int getTotalPages(String vmid, int status, int type) {
        String url = String.format("%s?type=%d&follow_status=%d&vmid=%s&ps=1&pn=1",
                BASE_URL, type, status, vmid);

        try {
            BilibiliApiResponse response = requestWithRetry(url, null);
            if (response != null && response.getCode() == 0 
                && response.getData() != null 
                && response.getData().getTotal() != null) {
                int total = response.getData().getTotal();
                return (int) Math.ceil((double) total / PAGE_SIZE) + 1;
            }
        } catch (Exception e) {
            logger.error("获取总页数失败", e);
        }

        return 0;
    }

    /**
     * 获取指定页的数据
     */
    private List<Bangumi> getPageData(String vmid, int status, int type, int page,
                                      boolean useWebp, String coverMirror, String sessdata) {
        String url = String.format("%s?type=%d&follow_status=%d&vmid=%s&ps=%d&pn=%d",
                BASE_URL, type, status, vmid, PAGE_SIZE, page);

        try {
            BilibiliApiResponse response = requestWithRetry(url, sessdata);
            if (response != null && response.getCode() == 0 
                && response.getData() != null 
                && response.getData().getList() != null) {
                return convertToBangumiList(response.getData().getList(), type, 
                                            useWebp, coverMirror, sessdata);
            }
        } catch (Exception e) {
            logger.error("获取第 {} 页数据失败", page, e);
        }

        return new ArrayList<>();
    }

    /**
     * 转换API响应数据为Bangumi对象列表
     */
    private List<Bangumi> convertToBangumiList(List<BilibiliApiResponse.BilibiliBangumiItem> items,
                                                int type, boolean useWebp, 
                                                String coverMirror, String sessdata) {
        List<Bangumi> result = new ArrayList<>();

        for (BilibiliApiResponse.BilibiliBangumiItem item : items) {
            Bangumi bangumi = new Bangumi();
            bangumi.setTitle(item.getTitle());
            bangumi.setType(item.getSeason_type_name());
            
            if (item.getAreas() != null && !item.getAreas().isEmpty()) {
                bangumi.setArea(item.getAreas().get(0).getName());
            }

            // 处理封面图片
            String cover = item.getCover();
            if (cover != null && !cover.isEmpty()) {
                try {
                    URL coverUrl = new URL(cover);
                    String protocol = "https";
                    String path = coverUrl.getPath();
                    if (useWebp && !path.contains("@")) {
                        path += "@220w_280h.webp";
                    }
                    String newCover = protocol + "://" + coverUrl.getHost() + 
                                     (coverUrl.getPort() != -1 ? ":" + coverUrl.getPort() : "") + 
                                     path + 
                                     (coverUrl.getQuery() != null ? "?" + coverUrl.getQuery() : "");
                    if (coverMirror != null && !coverMirror.isEmpty()) {
                        newCover = coverMirror + newCover;
                    }
                    bangumi.setCover(newCover);
                } catch (Exception e) {
                    bangumi.setCover(cover);
                }
            }

            bangumi.setTotalCount(formatTotalCount(item.getTotal_count(), type));
            bangumi.setId(item.getMedia_id());
            
            if (item.getStat() != null) {
                bangumi.setFollow(formatNumber(item.getStat().getFollow()));
                bangumi.setView(formatNumber(item.getStat().getView()));
                bangumi.setDanmaku(formatNumber(item.getStat().getDanmaku()));
                bangumi.setCoin(formatNumber(item.getStat().getCoin()));
            }

            if (item.getRating() != null && item.getRating().getScore() != null) {
                bangumi.setScore(String.valueOf(item.getRating().getScore()));
            } else {
                bangumi.setScore("-");
            }

            bangumi.setDes(item.getEvaluate());

            // 处理观看进度
            if (sessdata != null && !sessdata.isEmpty() && item.getProgress() != null) {
                int epStatus = extractProgress(item.getProgress());
                bangumi.setEpStatus(epStatus);
                
                int totalCount = item.getTotal_count() != null && item.getTotal_count() > 0 
                    ? item.getTotal_count() 
                    : (item.getNew_ep() != null && item.getNew_ep().getTitle() != null 
                       ? parseEpisodeNumber(item.getNew_ep().getTitle()) : 1);
                
                if (totalCount > 0) {
                    int progressPercent = Math.round((float) epStatus / totalCount * 100);
                    bangumi.setProgress(progressPercent);
                } else {
                    bangumi.setProgress(null);
                }
                
                bangumi.setNewEp(totalCount > 0 ? totalCount : 
                                (item.getNew_ep() != null ? parseEpisodeNumber(item.getNew_ep().getTitle()) : -1));
            } else {
                bangumi.setProgress(null);
                bangumi.setEpStatus(null);
                bangumi.setNewEp(item.getTotal_count() != null && item.getTotal_count() > 0 
                    ? item.getTotal_count() 
                    : (item.getNew_ep() != null ? parseEpisodeNumber(item.getNew_ep().getTitle()) : -1));
            }

            result.add(bangumi);
        }

        return result;
    }

    /**
     * 格式化数字（万、亿）
     */
    private String formatNumber(Long num) {
        if (num == null) {
            return "-";
        }

        if (num > HUNDRED_MILLION) {
            return String.format("%.1f 亿", num / (double) HUNDRED_MILLION);
        }

        if (num > TEN_THOUSAND) {
            return String.format("%.1f 万", num / (double) TEN_THOUSAND);
        }

        return String.valueOf(num);
    }

    /**
     * 格式化总集数
     */
    private String formatTotalCount(Integer count, int type) {
        if (count == null) {
            return "-";
        }
        if (count == -1) {
            return "未完结";
        }

        String unit = type == 1 ? "话" : "集";
        return "全" + count + unit;
    }

    /**
     * 从进度字符串中提取数字
     */
    private int extractProgress(String progress) {
        if (progress == null || progress.isEmpty()) {
            return 0;
        }
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(progress);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * 从剧集标题中解析集数
     */
    private int parseEpisodeNumber(String title) {
        if (title == null || title.isEmpty()) {
            return -1;
        }
        Pattern pattern = Pattern.compile("第(\\d+)");
        Matcher matcher = pattern.matcher(title);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * 带重试机制的HTTP请求
     */
    private BilibiliApiResponse requestWithRetry(String url, String sessdata) throws IOException {
        IOException lastException = null;

        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Request.Builder requestBuilder = new Request.Builder().url(url);
                if (sessdata != null && !sessdata.isEmpty()) {
                    requestBuilder.addHeader("Cookie", "SESSDATA=" + sessdata + ";");
                }

                Request request = requestBuilder.build();
                try (Response response = httpClient.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String json = response.body().string();
                        return gson.fromJson(json, BilibiliApiResponse.class);
                    } else {
                        throw new IOException("HTTP请求失败，状态码: " + response.code());
                    }
                }
            } catch (IOException e) {
                lastException = e;
                if (i < MAX_RETRIES - 1) {
                    logger.warn("请求失败，正在进行第 {} 次重试...", i + 1);
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IOException("请求被中断", ie);
                    }
                }
            }
        }

        if (lastException != null) {
            throw lastException;
        }
        return null;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(int status) {
        switch (status) {
            case 1:
                return "[想看]";
            case 2:
                return "[在看]";
            case 3:
                return "[已看]";
            default:
                return "[未知]";
        }
    }
}

