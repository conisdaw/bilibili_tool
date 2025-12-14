package moe.mikser.bilibili_api.model;

/**
 * 追番数据模型
 */
public class Bangumi {
    private String title;
    private String type;
    private String area;
    private String cover;
    private String totalCount;
    private Long id;
    private String follow;
    private String view;
    private String danmaku;
    private String coin;
    private String score;
    private String des;
    private Integer progress;
    private Integer epStatus;
    private Integer newEp;

    public Bangumi() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(String totalCount) {
        this.totalCount = totalCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFollow() {
        return follow;
    }

    public void setFollow(String follow) {
        this.follow = follow;
    }

    public String getView() {
        return view;
    }

    public void setView(String view) {
        this.view = view;
    }

    public String getDanmaku() {
        return danmaku;
    }

    public void setDanmaku(String danmaku) {
        this.danmaku = danmaku;
    }

    public String getCoin() {
        return coin;
    }

    public void setCoin(String coin) {
        this.coin = coin;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getDes() {
        return des;
    }

    public void setDes(String des) {
        this.des = des;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Integer getEpStatus() {
        return epStatus;
    }

    public void setEpStatus(Integer epStatus) {
        this.epStatus = epStatus;
    }

    public Integer getNewEp() {
        return newEp;
    }

    public void setNewEp(Integer newEp) {
        this.newEp = newEp;
    }
}

