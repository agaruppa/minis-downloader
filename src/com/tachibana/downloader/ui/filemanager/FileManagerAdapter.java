package com.tachibana.downloader.ui.filemanager;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.system.FileSystemFacade;
import com.tachibana.downloader.core.system.SystemFacadeHelper;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* loaded from: classes3.dex */
public class FileManagerAdapter extends ListAdapter<FileManagerNode, FileManagerAdapter.ViewHolder> {
    private static final String TAG = "FileManagerAdapter";
    private final ViewHolder.ClickListener clickListener;
    private final List<String> highlightFileTypes;
    private static final Comparator<FileManagerNode> directoryFirstCmp = new Comparator() { // from class: com.tachibana.downloader.ui.filemanager.FileManagerAdapter$$ExternalSyntheticLambda0
        @Override // java.util.Comparator
        public final int compare(Object obj, Object obj2) {
            return FileManagerAdapter.lambda$static$0((FileManagerNode) obj, (FileManagerNode) obj2);
        }
    };
    public static final DiffUtil.ItemCallback<FileManagerNode> diffCallback = new DiffUtil.ItemCallback<FileManagerNode>() { // from class: com.tachibana.downloader.ui.filemanager.FileManagerAdapter.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(FileManagerNode oldItem, FileManagerNode newItem) {
            return oldItem.equals(newItem);
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(FileManagerNode oldItem, FileManagerNode newItem) {
            return oldItem.equals(newItem);
        }
    };

    static /* synthetic */ int lambda$static$0(FileManagerNode fileManagerNode, FileManagerNode fileManagerNode2) {
        int compareTo = fileManagerNode.compareTo(fileManagerNode2);
        int compare = Boolean.compare(fileManagerNode2.isDirectory(), fileManagerNode.isDirectory());
        return compare == 0 ? compareTo : compare;
    }

    public FileManagerAdapter(List<String> highlightFileTypes, ViewHolder.ClickListener clickListener) {
        super(diffCallback);
        this.clickListener = clickListener;
        this.highlightFileTypes = highlightFileTypes;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filemanager, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.bind(getItem(position), this.highlightFileTypes, this.clickListener);
    }

    @Override // androidx.recyclerview.widget.ListAdapter
    public void submitList(List<FileManagerNode> list) {
        if (list != null) {
            Collections.sort(list, directoryFirstCmp);
        }
        super.submitList(list);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView fileIcon;
        private final TextView fileName;

        public interface ClickListener {
            void onItemClicked(FileManagerNode item);
        }

        public ViewHolder(View itemView) {
            super(itemView);
            this.fileName = (TextView) itemView.findViewById(R.id.file_name);
            this.fileIcon = (ImageView) itemView.findViewById(R.id.file_icon);
        }

        void bind(final FileManagerNode item, List<String> highlightFileTypes, final ClickListener listener) {
            Context context = this.itemView.getContext();
            this.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.filemanager.FileManagerAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$0(listener, item, view);
                }
            });
            this.itemView.setEnabled(item.isEnabled());
            if (item.isEnabled()) {
                FileSystemFacade fileSystemFacade = SystemFacadeHelper.getFileSystemFacade(context);
                if (highlightFileTypes != null && highlightFileTypes.contains(fileSystemFacade.getExtension(item.getName()))) {
                    this.fileName.setTextColor(ContextCompat.getColor(context, R.color.accent));
                } else {
                    TypedArray obtainStyledAttributes = context.obtainStyledAttributes(new TypedValue().data, new int[]{android.R.attr.textColorPrimary});
                    this.fileName.setTextColor(obtainStyledAttributes.getColor(0, 0));
                    obtainStyledAttributes.recycle();
                }
            } else {
                TypedArray obtainStyledAttributes2 = context.obtainStyledAttributes(new TypedValue().data, new int[]{android.R.attr.textColorSecondary});
                this.fileName.setTextColor(obtainStyledAttributes2.getColor(0, 0));
                obtainStyledAttributes2.recycle();
            }
            this.fileName.setText(item.getName());
            if (item.isDirectory()) {
                this.fileIcon.setImageResource(R.drawable.ic_folder_grey600_24dp);
                this.fileIcon.setContentDescription(context.getString(R.string.folder));
            } else {
                this.fileIcon.setImageResource(R.drawable.ic_file_grey600_24dp);
                this.fileIcon.setContentDescription(context.getString(R.string.file));
            }
        }

        static /* synthetic */ void lambda$bind$0(ClickListener clickListener, FileManagerNode fileManagerNode, View view) {
            if (clickListener != null) {
                clickListener.onItemClicked(fileManagerNode);
            }
        }
    }
}
