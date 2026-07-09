package com.example.youtubesearch;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;

public class Detailfragment extends Fragment {

    private ImageView detailImageView;
    private TextView detailTitleView;
    private TextView detailIdView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detailfragment, container, false);

        detailImageView = view.findViewById(R.id.detailImageView);
        detailTitleView = view.findViewById(R.id.detailTitleView);
        detailIdView = view.findViewById(R.id.detailIdView);

        return view;
    }


    public void updateVideoDetails(String title, String videoId, String thumbnailUrl) {
        if (detailTitleView != null && detailIdView != null && detailImageView != null) {
            detailTitleView.setText(title);
            detailIdView.setText("Video ID: " + videoId);


            Glide.with(this)
                    .load(thumbnailUrl)
                    .into(detailImageView);
        }
    }
}