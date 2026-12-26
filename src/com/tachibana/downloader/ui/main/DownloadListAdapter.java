package com.tachibana.downloader.ui.main;

import android.content.Context;
import android.text.format.Formatter;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.widget.PopupMenu;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.selection.ItemDetailsLookup;
import androidx.recyclerview.selection.ItemKeyProvider;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.vectordrawable.graphics.drawable.AnimatedVectorDrawableCompat;
import com.google.android.material.chip.Chip;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.model.data.StatusCode;
import com.tachibana.downloader.core.model.data.entity.DownloadPiece;
import com.tachibana.downloader.core.utils.DateUtils;
import com.tachibana.downloader.core.utils.MimeTypeUtils;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.Selectable;
import org.mozilla.universalchardet.prober.distributionanalysis.EUCTWDistributionAnalysis;

/* loaded from: classes3.dex */
public class DownloadListAdapter extends ListAdapter<DownloadItem, DownloadListAdapter.ViewHolder> implements Selectable<DownloadItem> {
    private static final int VIEW_ERROR = 2;
    private static final int VIEW_FINISH = 1;
    private static final int VIEW_QUEUE = 0;
    private static final int VIEW_REMOVED = 3;
    public static final DiffUtil.ItemCallback<DownloadItem> diffCallback = new DiffUtil.ItemCallback<DownloadItem>() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(DownloadItem oldItem, DownloadItem newItem) {
            return oldItem.equalsContent(newItem);
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(DownloadItem oldItem, DownloadItem newItem) {
            return oldItem.equals(newItem);
        }
    };
    private final ClickListener listener;
    private SelectionTracker<DownloadItem> selectionTracker;

    public interface ClickListener {
        void onItemClicked(DownloadItem item);
    }

    public interface ErrorClickListener extends ClickListener {
        void onItemMenuClicked(int menuId, DownloadItem item);

        void onItemResumeClicked(DownloadItem item);
    }

    public interface FinishClickListener extends ClickListener {
        void onItemMenuClicked(int menuId, DownloadItem item);
    }

    public interface QueueClickListener extends ClickListener {
        void onItemCancelClicked(DownloadItem item);

        void onItemPauseClicked(DownloadItem item);
    }

    public interface RemovedClickListener extends ClickListener {
        void onItemRemoveClicked(DownloadItem item);

        void onItemRetryClicked(DownloadItem item);
    }

    interface ViewHolderWithDetails {
        ItemDetails getItemDetails();
    }

    public DownloadListAdapter(ClickListener listener) {
        super(diffCallback);
        this.listener = listener;
    }

    public void setSelectionTracker(SelectionTracker<DownloadItem> selectionTracker) {
        this.selectionTracker = selectionTracker;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == 1) {
            return new FinishViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_download_list_finish, parent, false));
        }
        if (viewType == 2) {
            return new ErrorViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_download_list_error, parent, false));
        }
        if (viewType == 3) {
            return new RemovedViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_download_list_removed, parent, false));
        }
        return new QueueViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_download_list_queue, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        DownloadItem item = getItem(position);
        if (StatusCode.isStatusRemoved(item.info.statusCode)) {
            return 3;
        }
        if (StatusCode.isStatusError(item.info.statusCode)) {
            return 2;
        }
        return StatusCode.isStatusCompleted(item.info.statusCode) ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        DownloadItem item = getItem(position);
        SelectionTracker<DownloadItem> selectionTracker = this.selectionTracker;
        if (selectionTracker != null) {
            holder.setSelected(selectionTracker.isSelected(item));
        }
        if (holder instanceof QueueViewHolder) {
            ((QueueViewHolder) holder).bind(item, (QueueClickListener) this.listener);
        } else if (holder instanceof FinishViewHolder) {
            ((FinishViewHolder) holder).bind(item, (FinishClickListener) this.listener);
        } else if (holder instanceof ErrorViewHolder) {
            ((ErrorViewHolder) holder).bind(item, (ErrorClickListener) this.listener);
        } else if (holder instanceof RemovedViewHolder) {
            ((RemovedViewHolder) holder).bind(item, (RemovedClickListener) this.listener);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.tachibana.downloader.ui.Selectable
    public DownloadItem getItemKey(int position) {
        if (position < 0 || position >= getCurrentList().size()) {
            return null;
        }
        return getItem(position);
    }

    @Override // com.tachibana.downloader.ui.Selectable
    public int getItemPosition(DownloadItem key) {
        return getCurrentList().indexOf(key);
    }

    static int resolveThemeColor(Context context, int attr) {
        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.resourceId != 0) {
                return context.getResources().getColor(typedValue.resourceId);
            }
            return typedValue.data;
        }
        return -7829368;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements ViewHolderWithDetails {
        protected CardView cardView;
        protected TextView filename;
        private boolean isSelected;
        private DownloadItem selectionKey;
        protected TextView status;
        protected Chip statusChip;

        ViewHolder(View itemView) {
            super(itemView);
            this.filename = (TextView) itemView.findViewById(R.id.filename);
            this.status = (TextView) itemView.findViewById(R.id.status);
            this.statusChip = (Chip) itemView.findViewById(R.id.status_chip);
        }

        void bind(final DownloadItem item, final ClickListener listener) {
            Context context = this.itemView.getContext();
            this.selectionKey = item;
            CardView cardView = (CardView) this.itemView;
            this.cardView = cardView;
            if (this.isSelected) {
                cardView.setCardBackgroundColor(Utils.getAttributeColor(context, R.attr.selectableColor));
            } else {
                cardView.setCardBackgroundColor(Utils.getAttributeColor(context, R.attr.foreground));
            }
            this.cardView.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$0(listener, item, view);
                }
            });
            this.filename.setText(item.info.fileName);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$bind$0(ClickListener clickListener, DownloadItem downloadItem, View view) {
            if (this.isSelected || clickListener == null) {
                return;
            }
            clickListener.onItemClicked(downloadItem);
        }

        void setStatusChipColors(int backgroundAttr, int textAttr) {
            if (this.statusChip == null) {
                return;
            }
            Context context = this.statusChip.getContext();
            this.statusChip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(resolveThemeColor(context, backgroundAttr)));
            this.statusChip.setTextColor(resolveThemeColor(context, textAttr));
        }

        void setStatusChip(CharSequence text) {
            if (this.statusChip == null) {
                return;
            }
            if (text == null || text.length() == 0) {
                this.statusChip.setVisibility(8);
            } else {
                this.statusChip.setText(text);
                this.statusChip.setVisibility(0);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSelected(boolean isSelected) {
            this.isSelected = isSelected;
        }

        @Override // com.tachibana.downloader.ui.main.DownloadListAdapter.ViewHolderWithDetails
        public ItemDetails getItemDetails() {
            return new ItemDetails(this.selectionKey, getBindingAdapterPosition());
        }
    }

    public static class QueueViewHolder extends ViewHolder {
        private final ImageButton cancelButton;
        private AnimatedVectorDrawableCompat currAnim;
        private final ImageButton pauseButton;
        private final AnimatedVectorDrawableCompat pauseToPlayAnim;
        private final AnimatedVectorDrawableCompat playToPauseAnim;
        private final ProgressBar progressBar;

        QueueViewHolder(View itemView) {
            super(itemView);
            this.playToPauseAnim = AnimatedVectorDrawableCompat.create(itemView.getContext(), R.drawable.play_to_pause);
            this.pauseToPlayAnim = AnimatedVectorDrawableCompat.create(itemView.getContext(), R.drawable.pause_to_play);
            this.pauseButton = (ImageButton) itemView.findViewById(R.id.pause);
            ProgressBar progressBar = (ProgressBar) itemView.findViewById(R.id.progress);
            this.progressBar = progressBar;
            Utils.colorizeProgressBar(itemView.getContext(), progressBar);
            this.cancelButton = (ImageButton) itemView.findViewById(R.id.cancel);
        }

        void bind(final DownloadItem item, final QueueClickListener listener) {
            long j;
            long j2;
            String string;
            char c;
            String formatElapsedTime;
            super.bind(item, (ClickListener) listener);
            setPauseButtonState(StatusCode.isStatusStoppedOrPaused(item.info.statusCode));
            this.pauseButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$QueueViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$0(listener, item, view);
                }
            });
            this.cancelButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$QueueViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$1(listener, item, view);
                }
            });
            Context context = this.itemView.getContext();
            if (item.pieces.size() > 0) {
                long j3 = 0;
                long j4 = 0;
                for (DownloadPiece downloadPiece : item.pieces) {
                    j3 += item.info.getDownloadedBytes(downloadPiece);
                    j4 += downloadPiece.speed;
                }
                j = j3;
                j2 = j4;
            } else {
                j = 0;
                j2 = 0;
            }
            long calcETA = Utils.calcETA(item.info.totalBytes, j, j2);
            if (item.info.statusCode == 192) {
                this.progressBar.setVisibility(0);
                if (item.info.totalBytes > 0) {
                    c = 3;
                    int i = (int) ((100 * j) / item.info.totalBytes);
                    this.progressBar.setIndeterminate(false);
                    this.progressBar.setProgress(i);
                } else {
                    c = 3;
                    this.progressBar.setIndeterminate(true);
                }
                TextView textView = this.status;
                String formatFileSize = Formatter.formatFileSize(context, j);
                String string2 = item.info.totalBytes == -1 ? context.getString(R.string.not_available) : Formatter.formatFileSize(context, item.info.totalBytes);
                if (calcETA == -1) {
                    formatElapsedTime = Utils.INFINITY_SYMBOL;
                } else {
                    formatElapsedTime = DateUtils.formatElapsedTime(context, calcETA);
                }
                String formatFileSize2 = Formatter.formatFileSize(context, j2);
                Object[] objArr = new Object[4];
                objArr[0] = formatFileSize;
                objArr[1] = string2;
                objArr[2] = formatElapsedTime;
                objArr[c] = formatFileSize2;
                textView.setText(context.getString(R.string.download_queued_progress_template, objArr));
                setStatusChip(context.getString(R.string.download_running));
                setStatusChipColors(R.attr.colorPrimaryContainer, R.attr.colorOnPrimaryContainer);
                return;
            }
            switch (item.info.statusCode) {
                case StatusCode.STATUS_PENDING /* 190 */:
                    string = context.getString(R.string.pending);
                    break;
                case 191:
                case StatusCode.STATUS_RUNNING /* 192 */:
                case EUCTWDistributionAnalysis.HIGHBYTE_BEGIN /* 196 */:
                default:
                    string = "";
                    break;
                case StatusCode.STATUS_FETCH_METADATA /* 193 */:
                    string = context.getString(R.string.downloading_metadata);
                    break;
                case StatusCode.STATUS_WAITING_TO_RETRY /* 194 */:
                    string = context.getString(R.string.waiting_for_retry);
                    break;
                case StatusCode.STATUS_WAITING_FOR_NETWORK /* 195 */:
                    string = context.getString(R.string.waiting_for_network);
                    break;
                case StatusCode.STATUS_PAUSED /* 197 */:
                    string = context.getString(R.string.pause);
                    break;
                case StatusCode.STATUS_STOPPED /* 198 */:
                    string = context.getString(R.string.stopped);
                    break;
            }
            setStatusChip(string);
            setStatusChipColors(R.attr.colorSurfaceVariant, R.attr.colorOnSurfaceVariant);
            if (item.info.statusCode == 193) {
                this.progressBar.setVisibility(0);
                this.progressBar.setIndeterminate(true);
            } else {
                this.progressBar.setVisibility(8);
            }
            this.status.setText(context.getString(R.string.download_queued_template, Formatter.formatFileSize(context, j), item.info.totalBytes == -1 ? context.getString(R.string.not_available) : Formatter.formatFileSize(context, item.info.totalBytes), string));
        }

        /* synthetic */ void lambda$bind$0(QueueClickListener queueClickListener, DownloadItem downloadItem, View view) {
            if (queueClickListener != null) {
                queueClickListener.onItemPauseClicked(downloadItem);
            }
        }

        /* synthetic */ void lambda$bind$1(QueueClickListener queueClickListener, DownloadItem downloadItem, View view) {
            if (queueClickListener != null) {
                queueClickListener.onItemCancelClicked(downloadItem);
            }
        }

        void setPauseButtonState(boolean isPause) {
            AnimatedVectorDrawableCompat animatedVectorDrawableCompat = this.currAnim;
            AnimatedVectorDrawableCompat animatedVectorDrawableCompat2 = isPause ? this.pauseToPlayAnim : this.playToPauseAnim;
            this.currAnim = animatedVectorDrawableCompat2;
            this.pauseButton.setImageDrawable(animatedVectorDrawableCompat2);
            AnimatedVectorDrawableCompat animatedVectorDrawableCompat3 = this.currAnim;
            if (animatedVectorDrawableCompat3 != animatedVectorDrawableCompat) {
                animatedVectorDrawableCompat3.start();
            }
        }
    }

    public static class FinishViewHolder extends ViewHolder {
        private final ImageView icon;
        private final ImageButton menu;

        FinishViewHolder(View itemView) {
            super(itemView);
            this.icon = (ImageView) itemView.findViewById(R.id.icon);
            this.menu = (ImageButton) itemView.findViewById(R.id.menu);
        }

        void bind(final DownloadItem item, final FinishClickListener listener) {
            int i;
            super.bind(item, (ClickListener) listener);
            Context context = this.itemView.getContext();
            this.menu.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$FinishViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$1(listener, item, view);
                }
            });
            switch (AnonymousClass2.$SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.getCategory(item.info.mimeType).ordinal()]) {
                case 1:
                    i = R.drawable.ic_file_document_grey600_24dp;
                    break;
                case 2:
                    i = R.drawable.ic_image_grey600_24dp;
                    break;
                case 3:
                    i = R.drawable.ic_video_grey600_24dp;
                    break;
                case 4:
                    i = R.drawable.ic_android_grey600_24dp;
                    break;
                case 5:
                    i = R.drawable.ic_music_note_grey600_24dp;
                    break;
                case 6:
                    i = R.drawable.ic_zip_box_grey600_24dp;
                    break;
                default:
                    i = R.drawable.ic_file_grey600_24dp;
                    break;
            }
            this.icon.setImageDrawable(ContextCompat.getDrawable(context, i));
            String hostFromUrl = Utils.getHostFromUrl(item.info.url);
            TextView textView = this.status;
            if (hostFromUrl == null) {
                hostFromUrl = "";
            }
            textView.setText(context.getString(R.string.download_finished_template, hostFromUrl, item.info.totalBytes == -1 ? context.getString(R.string.not_available) : Formatter.formatFileSize(context, item.info.totalBytes)));
            setStatusChip(context.getString(R.string.finished));
            setStatusChipColors(R.attr.colorPrimaryContainer, R.attr.colorOnPrimaryContainer);
        }

        /* synthetic */ void lambda$bind$1(final FinishClickListener finishClickListener, final DownloadItem downloadItem, View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.download_item_popup);
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$FinishViewHolder$$ExternalSyntheticLambda1
                @Override // androidx.appcompat.widget.PopupMenu.OnMenuItemClickListener
                public final boolean onMenuItemClick(MenuItem menuItem) {
                    return lambda$bind$0(finishClickListener, downloadItem, menuItem);
                }
            });
            popupMenu.show();
        }

        /* synthetic */ boolean lambda$bind$0(FinishClickListener finishClickListener, DownloadItem downloadItem, MenuItem menuItem) {
            if (finishClickListener == null) {
                return true;
            }
            finishClickListener.onItemMenuClicked(menuItem.getItemId(), downloadItem);
            return true;
        }
    }

    /* renamed from: com.tachibana.downloader.ui.main.DownloadListAdapter$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category;

        static {
            int[] iArr = new int[MimeTypeUtils.Category.values().length];
            $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category = iArr;
            try {
                iArr[MimeTypeUtils.Category.DOCUMENT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.Category.IMAGE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.Category.VIDEO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.Category.APK.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.Category.AUDIO.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$tachibana$downloader$core$utils$MimeTypeUtils$Category[MimeTypeUtils.Category.ARCHIVE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    public static class RemovedViewHolder extends ViewHolder {
        private final ImageView icon;
        private final View removeButton;
        private final View retryButton;

        RemovedViewHolder(View itemView) {
            super(itemView);
            this.icon = (ImageView) itemView.findViewById(R.id.icon);
            this.retryButton = itemView.findViewById(R.id.removed_retry);
            this.removeButton = itemView.findViewById(R.id.removed_remove);
        }

        void bind(final DownloadItem item, final RemovedClickListener listener) {
            super.bind(item, (ClickListener) listener);
            Context context = this.itemView.getContext();
            long removedAt = item.info.dateRemoved > 0 ? item.info.dateRemoved : item.info.dateAdded;
            String dateText = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(new java.util.Date(removedAt));
            String sizeText = item.info.totalBytes <= 0 ? context.getString(R.string.not_available) : Formatter.formatFileSize(context, item.info.totalBytes);
            this.status.setText(context.getString(R.string.removed_on, dateText) + " \u00b7 " + sizeText);
            setStatusChip(context.getString(R.string.removed_chip));
            setStatusChipColors(R.attr.colorSurfaceVariant, R.attr.colorOnSurfaceVariant);
            this.icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_file_grey600_24dp));
            this.retryButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter.RemovedViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (listener != null) {
                        listener.onItemRetryClicked(item);
                    }
                }
            });
            this.removeButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter.RemovedViewHolder.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (listener != null) {
                        listener.onItemRemoveClicked(item);
                    }
                }
            });
        }
    }

    public static class ErrorViewHolder extends ViewHolder {
        private final TextView error;
        private final ImageButton menu;
        private final ImageButton resumeButton;

        ErrorViewHolder(View itemView) {
            super(itemView);
            this.resumeButton = (ImageButton) itemView.findViewById(R.id.resume);
            this.menu = (ImageButton) itemView.findViewById(R.id.menu);
            this.error = (TextView) itemView.findViewById(R.id.error);
        }

        void bind(final DownloadItem item, final ErrorClickListener listener) {
            super.bind(item, (ClickListener) listener);
            Context context = this.itemView.getContext();
            this.resumeButton.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$ErrorViewHolder$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$0(listener, item, view);
                }
            });
            this.menu.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$ErrorViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$2(listener, item, view);
                }
            });
            String hostFromUrl = Utils.getHostFromUrl(item.info.url);
            TextView textView = this.status;
            if (hostFromUrl == null) {
                hostFromUrl = "";
            }
            textView.setText(context.getString(R.string.download_finished_template, hostFromUrl, item.info.totalBytes == -1 ? context.getString(R.string.not_available) : Formatter.formatFileSize(context, item.info.totalBytes)));
            setStatusChip(context.getString(R.string.error));
            setStatusChipColors(R.attr.colorSurfaceVariant, R.attr.colorError);
            if (StatusCode.isStatusError(item.info.statusCode) && item.info.statusMsg != null) {
                this.error.setVisibility(0);
                this.error.setText(context.getString(R.string.error_template, item.info.statusMsg));
            } else {
                this.error.setVisibility(8);
            }
        }

        /* synthetic */ void lambda$bind$0(ErrorClickListener errorClickListener, DownloadItem downloadItem, View view) {
            if (errorClickListener != null) {
                errorClickListener.onItemResumeClicked(downloadItem);
            }
        }

        /* synthetic */ void lambda$bind$2(final ErrorClickListener errorClickListener, final DownloadItem downloadItem, View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.download_item_popup);
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.tachibana.downloader.ui.main.DownloadListAdapter$ErrorViewHolder$$ExternalSyntheticLambda2
                @Override // androidx.appcompat.widget.PopupMenu.OnMenuItemClickListener
                public final boolean onMenuItemClick(MenuItem menuItem) {
                    return lambda$bind$1(errorClickListener, downloadItem, menuItem);
                }
            });
            popupMenu.show();
        }

        /* synthetic */ boolean lambda$bind$1(ErrorClickListener errorClickListener, DownloadItem downloadItem, MenuItem menuItem) {
            if (errorClickListener == null) {
                return true;
            }
            errorClickListener.onItemMenuClicked(menuItem.getItemId(), downloadItem);
            return true;
        }
    }

    public static final class KeyProvider extends ItemKeyProvider<DownloadItem> {
        private final Selectable<DownloadItem> selectable;

        KeyProvider(Selectable<DownloadItem> selectable) {
            super(0);
            this.selectable = selectable;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // androidx.recyclerview.selection.ItemKeyProvider
        public DownloadItem getKey(int position) {
            return this.selectable.getItemKey(position);
        }

        @Override // androidx.recyclerview.selection.ItemKeyProvider
        public int getPosition(DownloadItem key) {
            return this.selectable.getItemPosition(key);
        }
    }

    public static final class ItemDetails extends ItemDetailsLookup.ItemDetails<DownloadItem> {
        private final int adapterPosition;
        private final DownloadItem selectionKey;

        ItemDetails(DownloadItem selectionKey, int adapterPosition) {
            this.selectionKey = selectionKey;
            this.adapterPosition = adapterPosition;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // androidx.recyclerview.selection.ItemDetailsLookup.ItemDetails
        public DownloadItem getSelectionKey() {
            return this.selectionKey;
        }

        @Override // androidx.recyclerview.selection.ItemDetailsLookup.ItemDetails
        public int getPosition() {
            return this.adapterPosition;
        }
    }

    public static class ItemLookup extends ItemDetailsLookup<DownloadItem> {
        private final RecyclerView recyclerView;

        ItemLookup(RecyclerView recyclerView) {
            this.recyclerView = recyclerView;
        }

        @Override // androidx.recyclerview.selection.ItemDetailsLookup
        public ItemDetailsLookup.ItemDetails<DownloadItem> getItemDetails(MotionEvent e) {
            View findChildViewUnder = this.recyclerView.findChildViewUnder(e.getX(), e.getY());
            if (findChildViewUnder == null) {
                return null;
            }
            RecyclerView.ViewHolder childViewHolder = this.recyclerView.getChildViewHolder(findChildViewUnder);
            if (childViewHolder instanceof ViewHolder) {
                return ((ViewHolder) childViewHolder).getItemDetails();
            }
            return null;
        }
    }
}
