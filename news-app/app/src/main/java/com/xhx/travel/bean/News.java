package com.xhx.travel.bean;

import java.util.ArrayList;
import java.util.List;

public class News {
    private String title;
    private String content;
    private String crawlTime;
    private String publisher;
    private String category;
    private String video;
    private String image;
    private String url;
    private String newsID;

    public News(String title, String content, String crawlTime, String publisher, String category, String video, String image, String url, String newsID) {
        this.title = title;
        this.content = content;
        this.crawlTime = crawlTime;
        this.publisher = publisher;
        this.category = category;
        this.video = video;
        this.image = image;
        this.url = url;
        this.newsID = newsID;
    }

    public String getCover() {
        if (!image.equals("[]")) {
            String images = image.substring(1, image.length() - 1);
            String[] split = images.split(",");
            return split[0];
        }
        return null;
    }

    public List<String> getImages() {
        ArrayList<String> strings = new ArrayList<>();
        if (!image.equals("[]")) {
            String images = image.substring(1, image.length() - 1);
            String[] split = images.split(",");
            for (String s : split) {
                strings.add(s);
            }
            return strings;
        }
        return strings;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCrawlTime() {
        return crawlTime;
    }

    public void setCrawlTime(String crawlTime) {
        this.crawlTime = crawlTime;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getNewsID() {
        return newsID;
    }

    public void setNewsID(String newsID) {
        this.newsID = newsID;
    }
}
