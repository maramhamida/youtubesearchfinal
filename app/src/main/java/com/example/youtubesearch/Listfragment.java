package com.example.youtubesearch;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Listfragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private videoAdapter adapter;
    private List<video> videoList;

    private static final String API_KEY = "AIzaSyBLJESBCoWj_L7fspz2qhWTH23--63vPVk"; // ضعي المفتاح هنا
    private static final String API_URL = "https://www.googleapis.com/youtube/v3/search?part=snippet&q=Android+Programming&type=video&maxResults=15&key=" + API_KEY;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_listfragment, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        videoList = new ArrayList<>();

        // التعديل هنا: إرسال الفيديو للـ MainActivity عند النقر
        adapter = new videoAdapter(videoList, video -> {
            ((MainActivity) requireActivity()).onVideoSelected(video);
        });

        recyclerView.setAdapter(adapter);

        new FetchYouTubeDataTask().execute(API_URL);

        return view;
    }
    // دالة للبحث داخل الفيديوهات المحملة
    public void filterVideos(String text) {
        // إذا كان نص البحث فارغاً، نعيد عرض كل الفيديوهات الأصلية
        if (text == null || text.isEmpty()) {
            adapter.filterList(videoList);
            return;
        }

        List<video> filteredList = new ArrayList<>();
        for (video item : videoList) {
            // البحث
            if (item.getTitle().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.filterList(filteredList);
    }
    private class FetchYouTubeDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected String doInBackground(String... strings) {
            String urlString = strings[0];
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                return result.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }


        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            progressBar.setVisibility(View.GONE);

            if (result != null) {
                try {
                    JSONObject jsonObject = new JSONObject(result);
                    JSONArray items = jsonObject.getJSONArray("items");

                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);

                        JSONObject idObject = item.getJSONObject("id");

                        if (idObject.has("videoId")) {
                            String videoId = idObject.getString("videoId");
                            JSONObject snippet = item.getJSONObject("snippet");
                            String title = snippet.getString("title");

                            String thumbnailUrl = snippet.getJSONObject("thumbnails")
                                    .getJSONObject("high")
                                    .getString("url");

                            videoList.add(new video(videoId, title, thumbnailUrl));
                        }
                    }

                    adapter.filterList(videoList);

                    if (!videoList.isEmpty()) {
                        ((MainActivity) requireActivity()).setDefaultVideo(videoList.get(0));
                    }

                    showNotification("success", "The effective videos were displayed.!");

                } catch (Exception e) {
                    e.printStackTrace();
                    showNotification("wrong", "An error occurred while reading the data.");
                }
            } else {
                // التعديل هنا: هذا الجزء سيعمل عندما لا يكون هناك إنترنت ويرجع الـ result كـ null
                showNotification("Connection error", "Please ensure you are connected to the Internet.");
            }
        }    }
    @android.annotation.SuppressLint("MissingPermission")
    private void showNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) requireActivity().getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "youtube_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "YouTube Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        notificationManager.notify(1, builder.build());
    }
    public void searchNewVideosFromYouTube(String query) {
        videoList.clear();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        String formattedQuery = query.replace(" ", "+");
        String newApiUrl = "https://www.googleapis.com/youtube/v3/search?part=snippet&q=" + formattedQuery + "&type=video&maxResults=15&key=" + API_KEY;

        new FetchYouTubeDataTask().execute(newApiUrl);
    }
    public void refreshRecyclerView() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}