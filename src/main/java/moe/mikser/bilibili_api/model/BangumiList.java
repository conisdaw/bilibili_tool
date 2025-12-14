package moe.mikser.bilibili_api.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 追番列表数据模型，包含想看、在看、看过三个列表
 */
public class BangumiList {
    private List<Bangumi> wantWatch = new ArrayList<>();
    private List<Bangumi> watching = new ArrayList<>();
    private List<Bangumi> watched = new ArrayList<>();

    public BangumiList() {
    }

    public List<Bangumi> getWantWatch() {
        return wantWatch;
    }

    public void setWantWatch(List<Bangumi> wantWatch) {
        this.wantWatch = wantWatch != null ? wantWatch : new ArrayList<>();
    }

    public List<Bangumi> getWatching() {
        return watching;
    }

    public void setWatching(List<Bangumi> watching) {
        this.watching = watching != null ? watching : new ArrayList<>();
    }

    public List<Bangumi> getWatched() {
        return watched;
    }

    public void setWatched(List<Bangumi> watched) {
        this.watched = watched != null ? watched : new ArrayList<>();
    }
}

