package com.tachibana.downloader.ui.main;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/* loaded from: classes3.dex */
public class DownloadListPagerAdapter extends FragmentStateAdapter {
    public static final int COMPLETED_FRAG_POS = 1;
    public static final int NUM_FRAGMENTS = 3;
    public static final int QUEUED_FRAG_POS = 0;
    public static final int REMOVED_FRAG_POS = 2;

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return 3;
    }

    public DownloadListPagerAdapter(FragmentActivity fa) {
        super(fa);
    }

    @Override // androidx.viewpager2.adapter.FragmentStateAdapter
    public Fragment createFragment(int position) {
        if (position == 0) {
            return QueuedDownloadsFragment.newInstance();
        }
        if (position == 1) {
            return FinishedDownloadsFragment.newInstance();
        }
        if (position == 2) {
            return RemovedDownloadsFragment.newInstance();
        }
        return new Fragment();
    }
}
