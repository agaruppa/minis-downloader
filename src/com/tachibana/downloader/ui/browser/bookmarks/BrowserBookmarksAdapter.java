package com.tachibana.downloader.ui.browser.bookmarks;

import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.PopupMenu;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.selection.ItemDetailsLookup;
import androidx.recyclerview.selection.ItemKeyProvider;
import androidx.recyclerview.selection.SelectionTracker;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.tachibana.downloader.R;
import com.tachibana.downloader.databinding.ItemBrowserBookmarksListBinding;
import com.tachibana.downloader.ui.Selectable;
import java.util.Collections;
import java.util.List;

/* loaded from: classes3.dex */
public class BrowserBookmarksAdapter extends ListAdapter<BrowserBookmarkItem, BrowserBookmarksAdapter.ViewHolder> implements Selectable<BrowserBookmarkItem> {
    public static final DiffUtil.ItemCallback<BrowserBookmarkItem> diffCallback = new DiffUtil.ItemCallback<BrowserBookmarkItem>() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(BrowserBookmarkItem oldItem, BrowserBookmarkItem newItem) {
            return oldItem.equalsContent(newItem);
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(BrowserBookmarkItem oldItem, BrowserBookmarkItem newItem) {
            return oldItem.equals(newItem);
        }
    };
    private final ClickListener listener;
    private SelectionTracker<BrowserBookmarkItem> selectionTracker;

    public interface ClickListener {
        void onItemClicked(BrowserBookmarkItem item);

        void onItemMenuClicked(int menuId, BrowserBookmarkItem item);
    }

    interface ViewHolderWithDetails {
        ItemDetails getItemDetails();
    }

    protected BrowserBookmarksAdapter(ClickListener listener) {
        super(diffCallback);
        this.listener = listener;
    }

    public void setSelectionTracker(SelectionTracker<BrowserBookmarkItem> selectionTracker) {
        this.selectionTracker = selectionTracker;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder((ItemBrowserBookmarksListBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.item_browser_bookmarks_list, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder holder, int position) {
        BrowserBookmarkItem item = getItem(position);
        SelectionTracker<BrowserBookmarkItem> selectionTracker = this.selectionTracker;
        if (selectionTracker != null) {
            holder.setSelected(selectionTracker.isSelected(item));
        }
        holder.bind(item, this.listener);
    }

    @Override // androidx.recyclerview.widget.ListAdapter
    public void submitList(List<BrowserBookmarkItem> list) {
        if (list != null) {
            Collections.sort(list);
        }
        super.submitList(list);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.tachibana.downloader.ui.Selectable
    public BrowserBookmarkItem getItemKey(int position) {
        if (position < 0 || position >= getCurrentList().size()) {
            return null;
        }
        return getItem(position);
    }

    @Override // com.tachibana.downloader.ui.Selectable
    public int getItemPosition(BrowserBookmarkItem key) {
        return getCurrentList().indexOf(key);
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements ViewHolderWithDetails {
        private final ItemBrowserBookmarksListBinding binding;
        private boolean isSelected;
        private BrowserBookmarkItem selectionKey;

        public ViewHolder(ItemBrowserBookmarksListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(final BrowserBookmarkItem item, final ClickListener listener) {
            Drawable drawable;
            this.selectionKey = item;
            this.binding.menu.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter$ViewHolder$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$1(listener, item, view);
                }
            });
            this.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter$ViewHolder$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    lambda$bind$2(listener, item, view);
                }
            });
            this.binding.name.setText(item.name);
            this.binding.url.setText(item.url);
            TypedArray obtainStyledAttributes = this.itemView.getContext().obtainStyledAttributes(new TypedValue().data, new int[]{R.attr.selectableColor, R.attr.defaultRectRipple});
            if (this.isSelected) {
                drawable = obtainStyledAttributes.getDrawable(0);
            } else {
                drawable = obtainStyledAttributes.getDrawable(1);
            }
            if (drawable != null) {
                this.itemView.setBackground(drawable);
            }
            obtainStyledAttributes.recycle();
        }

        /* synthetic */ void lambda$bind$1(final ClickListener clickListener, final BrowserBookmarkItem browserBookmarkItem, View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.browser_bookmark_popup);
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter$ViewHolder$$ExternalSyntheticLambda0
                @Override // androidx.appcompat.widget.PopupMenu.OnMenuItemClickListener
                public final boolean onMenuItemClick(MenuItem menuItem) {
                    return lambda$bind$0(clickListener, browserBookmarkItem, menuItem);
                }
            });
            popupMenu.show();
        }

        /* synthetic */ boolean lambda$bind$0(ClickListener clickListener, BrowserBookmarkItem browserBookmarkItem, MenuItem menuItem) {
            if (clickListener == null) {
                return true;
            }
            clickListener.onItemMenuClicked(menuItem.getItemId(), browserBookmarkItem);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$bind$2(ClickListener clickListener, BrowserBookmarkItem browserBookmarkItem, View view) {
            if (this.isSelected || clickListener == null) {
                return;
            }
            clickListener.onItemClicked(browserBookmarkItem);
        }

        public void setSelected(boolean selected) {
            this.isSelected = selected;
        }

        @Override // com.tachibana.downloader.ui.browser.bookmarks.BrowserBookmarksAdapter.ViewHolderWithDetails
        public ItemDetails getItemDetails() {
            return new ItemDetails(this.selectionKey, getBindingAdapterPosition());
        }
    }

    public static final class KeyProvider extends ItemKeyProvider<BrowserBookmarkItem> {
        private final Selectable<BrowserBookmarkItem> selectable;

        KeyProvider(Selectable<BrowserBookmarkItem> selectable) {
            super(0);
            this.selectable = selectable;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // androidx.recyclerview.selection.ItemKeyProvider
        public BrowserBookmarkItem getKey(int position) {
            return this.selectable.getItemKey(position);
        }

        @Override // androidx.recyclerview.selection.ItemKeyProvider
        public int getPosition(BrowserBookmarkItem key) {
            return this.selectable.getItemPosition(key);
        }
    }

    public static final class ItemDetails extends ItemDetailsLookup.ItemDetails<BrowserBookmarkItem> {
        private final int adapterPosition;
        private final BrowserBookmarkItem selectionKey;

        ItemDetails(BrowserBookmarkItem selectionKey, int adapterPosition) {
            this.selectionKey = selectionKey;
            this.adapterPosition = adapterPosition;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // androidx.recyclerview.selection.ItemDetailsLookup.ItemDetails
        public BrowserBookmarkItem getSelectionKey() {
            return this.selectionKey;
        }

        @Override // androidx.recyclerview.selection.ItemDetailsLookup.ItemDetails
        public int getPosition() {
            return this.adapterPosition;
        }
    }

    public static class ItemLookup extends ItemDetailsLookup<BrowserBookmarkItem> {
        private final RecyclerView recyclerView;

        ItemLookup(RecyclerView recyclerView) {
            this.recyclerView = recyclerView;
        }

        @Override // androidx.recyclerview.selection.ItemDetailsLookup
        public ItemDetailsLookup.ItemDetails<BrowserBookmarkItem> getItemDetails(MotionEvent e) {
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
