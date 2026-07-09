package com.example.youtubesearch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class videoAdapter extends RecyclerView.Adapter<videoAdapter.VideoViewHolder> {

    private List<video> videoList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(video video);
    }

    public videoAdapter(List<video> videoList, OnItemClickListener listener) {
        this.videoList = videoList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        video video = videoList.get(position);
        holder.titleTextView.setText(video.getTitle());

        Glide.with(holder.itemView.getContext())
                .load(video.getThumbnailUrl())
                .into(holder.thumbnailImageView);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(video));
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }
    public void filterList(List<video> filteredList) {
        this.videoList = filteredList;
        notifyDataSetChanged();
    }
    static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        ImageView thumbnailImageView;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.videoTitle);
            thumbnailImageView = itemView.findViewById(R.id.videoThumbnail);
        }
    }
}