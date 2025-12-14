package moe.mikser.bilibili_api.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 额外数据文件格式模型
 * 支持 wantWatchExtra, watchingExtra, watchedExtra 字段名
 */
public class ExtraBangumiList {
    private List<Bangumi> wantWatchExtra;
    private List<Bangumi> watchingExtra;
    private List<Bangumi> watchedExtra;

    public ExtraBangumiList() {
    }

    public List<Bangumi> getWantWatchExtra() {
        return wantWatchExtra != null ? wantWatchExtra : new ArrayList<>();
    }

    public void setWantWatchExtra(List<Bangumi> wantWatchExtra) {
        this.wantWatchExtra = wantWatchExtra;
    }

    public List<Bangumi> getWatchingExtra() {
        return watchingExtra != null ? watchingExtra : new ArrayList<>();
    }

    public void setWatchingExtra(List<Bangumi> watchingExtra) {
        this.watchingExtra = watchingExtra;
    }

    public List<Bangumi> getWatchedExtra() {
        return watchedExtra != null ? watchedExtra : new ArrayList<>();
    }

    public void setWatchedExtra(List<Bangumi> watchedExtra) {
        this.watchedExtra = watchedExtra;
    }
}

