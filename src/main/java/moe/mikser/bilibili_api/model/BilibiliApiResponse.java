package moe.mikser.bilibili_api.model;

/**
 * 哔哩哔哩 API 响应包装类
 */
public class BilibiliApiResponse {
    private Integer code;
    private String message;
    private BilibiliApiData data;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public BilibiliApiData getData() {
        return data;
    }

    public void setData(BilibiliApiData data) {
        this.data = data;
    }

    public static class BilibiliApiData {
        private Integer total;
        private java.util.List<BilibiliBangumiItem> list;

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer total) {
            this.total = total;
        }

        public java.util.List<BilibiliBangumiItem> getList() {
            return list;
        }

        public void setList(java.util.List<BilibiliBangumiItem> list) {
            this.list = list;
        }
    }

    public static class BilibiliBangumiItem {
        private String title;
        private String season_type_name;
        private java.util.List<Area> areas;
        private String cover;
        private Integer total_count;
        private Long media_id;
        private Stat stat;
        private Rating rating;
        private String evaluate;
        private String progress;
        private NewEp new_ep;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSeason_type_name() {
            return season_type_name;
        }

        public void setSeason_type_name(String season_type_name) {
            this.season_type_name = season_type_name;
        }

        public java.util.List<Area> getAreas() {
            return areas;
        }

        public void setAreas(java.util.List<Area> areas) {
            this.areas = areas;
        }

        public String getCover() {
            return cover;
        }

        public void setCover(String cover) {
            this.cover = cover;
        }

        public Integer getTotal_count() {
            return total_count;
        }

        public void setTotal_count(Integer total_count) {
            this.total_count = total_count;
        }

        public Long getMedia_id() {
            return media_id;
        }

        public void setMedia_id(Long media_id) {
            this.media_id = media_id;
        }

        public Stat getStat() {
            return stat;
        }

        public void setStat(Stat stat) {
            this.stat = stat;
        }

        public Rating getRating() {
            return rating;
        }

        public void setRating(Rating rating) {
            this.rating = rating;
        }

        public String getEvaluate() {
            return evaluate;
        }

        public void setEvaluate(String evaluate) {
            this.evaluate = evaluate;
        }

        public String getProgress() {
            return progress;
        }

        public void setProgress(String progress) {
            this.progress = progress;
        }

        public NewEp getNew_ep() {
            return new_ep;
        }

        public void setNew_ep(NewEp new_ep) {
            this.new_ep = new_ep;
        }
    }

    public static class Area {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class Stat {
        private Long follow;
        private Long view;
        private Long danmaku;
        private Long coin;

        public Long getFollow() {
            return follow;
        }

        public void setFollow(Long follow) {
            this.follow = follow;
        }

        public Long getView() {
            return view;
        }

        public void setView(Long view) {
            this.view = view;
        }

        public Long getDanmaku() {
            return danmaku;
        }

        public void setDanmaku(Long danmaku) {
            this.danmaku = danmaku;
        }

        public Long getCoin() {
            return coin;
        }

        public void setCoin(Long coin) {
            this.coin = coin;
        }
    }

    public static class Rating {
        private Double score;

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }
    }

    public static class NewEp {
        private String title;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}

