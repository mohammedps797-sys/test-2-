package com.example.jamal1;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class YouTubeResponse {
    @SerializedName("items")
    public List<VideoItem> items;

    public static class VideoItem {
        @SerializedName("snippet")
        public Snippet snippet;
    }

    public static class Snippet {
        @SerializedName("title")
        public String title;

        @SerializedName("description")
        public String description;

        @SerializedName("publishedAt")
        public String publishedAt;

        @SerializedName("channelTitle")
        public String channelTitle;

        @SerializedName("thumbnails")
        public Thumbnails thumbnails;
    }

    public static class Thumbnails {
        @SerializedName("high")
        public Thumbnail high;

        @SerializedName("medium")
        public Thumbnail medium;

        @SerializedName("default")
        public Thumbnail defaultThumb;
    }

    public static class Thumbnail {
        @SerializedName("url")
        public String url;
    }
}