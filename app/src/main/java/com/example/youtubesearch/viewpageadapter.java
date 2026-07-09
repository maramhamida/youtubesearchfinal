package com.example.youtubesearch;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class viewpageadapter extends FragmentStateAdapter {

    public Listfragment listFragment = new Listfragment();
    public Detailfragment detailFragment = new Detailfragment();

    public viewpageadapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return listFragment;
        } else {
            return detailFragment;
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}