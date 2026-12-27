package com.example.jamal1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final Context context;
    private List<YouTubeResponse.VideoItem> videoList = new ArrayList<>();

    public VideoAdapter(Context context) {
        this.context = context;
    }

    public void setVideos(List<YouTubeResponse.VideoItem> videos) {
        this.videoList = (videos != null) ? videos : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        YouTubeResponse.Snippet snippet = videoList.get(position).snippet;
        if (snippet == null) return;

        // فك رموز HTML مثل &amp; أو &#39; في العنوان والوصف
        String cleanTitle = snippet.title != null
                ? HtmlCompat.fromHtml(snippet.title, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                : "";
        String cleanDesc = snippet.description != null
                ? HtmlCompat.fromHtml(snippet.description, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                : "No description available";

        holder.tvTitle.setText(cleanTitle);
        holder.tvChannel.setText(snippet.channelTitle != null ? snippet.channelTitle : "");
        holder.tvDescription.setText(cleanDesc);

        // تنسيق التاريخ ليظهر بشكل مرتب (YYYY-MM-DD)
        String date = snippet.publishedAt != null && snippet.publishedAt.length() >= 10
                ? snippet.publishedAt.substring(0, 10)
                : "";
        holder.tvPublishTime.setText(date);

        // جلب رابط الصورة (يفضل الجودة العالية إن توفرت)
        String thumbUrl = null;
        if (snippet.thumbnails != null) {
            if (snippet.thumbnails.high != null) {
                thumbUrl = snippet.thumbnails.high.url;
            } else if (snippet.thumbnails.medium != null) {
                thumbUrl = snippet.thumbnails.medium.url;
            } else if (snippet.thumbnails.defaultThumb != null) {
                thumbUrl = snippet.thumbnails.defaultThumb.url;
            }
        }

        // تحميل الصورة باستخدام Glide
        Glide.with(context)
                .load(thumbUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.ivThumbnail);
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvTitle, tvChannel, tvPublishTime, tvDescription;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvPublishTime = itemView.findViewById(R.id.tvPublishTime);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}