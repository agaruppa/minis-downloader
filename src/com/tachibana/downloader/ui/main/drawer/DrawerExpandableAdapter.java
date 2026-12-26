package com.tachibana.downloader.ui.main.drawer;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemState;
import com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemAdapter;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemViewHolder;
import com.tachibana.downloader.R;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.customview.ExpansionHeader;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class DrawerExpandableAdapter extends AbstractExpandableItemAdapter<DrawerExpandableAdapter.GroupViewHolder, DrawerExpandableAdapter.ItemViewHolder> {
    private final RecyclerViewExpandableItemManager drawerItemManager;
    private final List<DrawerGroup> groups;
    private final SelectionListener listener;

    public interface SelectionListener {
        void onItemSelected(DrawerGroup group, DrawerGroupItem item);
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemAdapter, com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public int getChildItemViewType(int groupPosition, int childPosition) {
        return 0;
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemAdapter, com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public int getGroupItemViewType(int groupPosition) {
        return 0;
    }

    public DrawerExpandableAdapter(List<DrawerGroup> groups, RecyclerViewExpandableItemManager drawerItemManager, SelectionListener listener) {
        this.groups = new ArrayList(groups);
        this.drawerItemManager = drawerItemManager;
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public GroupViewHolder onCreateGroupViewHolder(ViewGroup parent, int viewType) {
        return new GroupViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.drawer_group_header, parent, false));
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public ItemViewHolder onCreateChildViewHolder(ViewGroup parent, int viewType) {
        return new ItemViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.drawer_item, parent, false));
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public void onBindGroupViewHolder(GroupViewHolder holder, int groupPosition, int viewType) {
        DrawerGroup drawerGroup = this.groups.get(groupPosition);
        if (drawerGroup == null) {
            return;
        }
        holder.bind(drawerGroup);
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public void onBindChildViewHolder(ItemViewHolder holder, final int groupPosition, int childPosition, int viewType) {
        final DrawerGroupItem drawerGroupItem;
        final DrawerGroup drawerGroup = this.groups.get(groupPosition);
        if (drawerGroup == null || (drawerGroupItem = drawerGroup.items.get(childPosition)) == null) {
            return;
        }
        holder.bind(drawerGroup, drawerGroupItem);
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.tachibana.downloader.ui.main.drawer.DrawerExpandableAdapter$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DrawerExpandableAdapter.this.lambda$onBindChildViewHolder$0(drawerGroup, drawerGroupItem, groupPosition, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onBindChildViewHolder$0(DrawerGroup drawerGroup, DrawerGroupItem drawerGroupItem, int i, View view) {
        if (drawerGroup.isItemSelected(drawerGroupItem.id)) {
            return;
        }
        drawerGroup.selectItem(drawerGroupItem.id);
        this.drawerItemManager.notifyChildrenOfGroupItemChanged(i);
        SelectionListener selectionListener = this.listener;
        if (selectionListener != null) {
            selectionListener.onItemSelected(drawerGroup, drawerGroupItem);
        }
    }

    public DrawerGroup getGroup(int position) {
        if (position < 0 || position >= getGroupCount()) {
            throw new IndexOutOfBoundsException("position=" + position);
        }
        return this.groups.get(position);
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public int getGroupCount() {
        return this.groups.size();
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public int getChildCount(int groupPosition) {
        DrawerGroup drawerGroup = this.groups.get(groupPosition);
        if (drawerGroup == null) {
            return 0;
        }
        return drawerGroup.items.size();
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public long getGroupId(int groupPosition) {
        DrawerGroup drawerGroup = this.groups.get(groupPosition);
        if (drawerGroup == null) {
            return -1L;
        }
        return drawerGroup.id;
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public long getChildId(int groupPosition, int childPosition) {
        DrawerGroupItem drawerGroupItem;
        DrawerGroup drawerGroup = this.groups.get(groupPosition);
        if (drawerGroup == null || (drawerGroupItem = drawerGroup.items.get(childPosition)) == null) {
            return -1L;
        }
        return drawerGroupItem.id;
    }

    @Override // com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemAdapter
    public boolean onCheckCanExpandOrCollapseGroup(GroupViewHolder holder, int groupPosition, int x, int y, boolean expand) {
        return holder.itemView.isEnabled() && holder.itemView.isClickable();
    }

    public static class GroupViewHolder extends AbstractExpandableItemViewHolder {
        private final ExpansionHeader groupHeader;

        GroupViewHolder(View itemView) {
            super(itemView);
            this.groupHeader = (ExpansionHeader) itemView;
        }

        void bind(DrawerGroup group) {
            this.groupHeader.setText(group.name);
            ExpandableItemState expandState = getExpandState();
            if (expandState.isUpdated()) {
                this.groupHeader.setExpanded(expandState.isExpanded(), expandState.hasExpandedStateChanged());
            }
        }
    }

    public static class ItemViewHolder extends AbstractExpandableItemViewHolder {
        private final ImageView icon;
        private final TextView name;

        ItemViewHolder(View itemView) {
            super(itemView);
            this.icon = (ImageView) itemView.findViewById(R.id.icon);
            this.name = (TextView) itemView.findViewById(R.id.name);
        }

        void bind(DrawerGroup group, DrawerGroupItem item) {
            Context context = this.itemView.getContext();
            this.name.setText(item.name);
            if (item.iconResId != -1) {
                this.icon.setImageResource(item.iconResId);
            }
            if (group.isItemSelected(item.id)) {
                this.itemView.setBackgroundColor(Utils.getAttributeColor(context, R.attr.selectableDrawer));
                return;
            }
            TypedArray obtainStyledAttributes = context.obtainStyledAttributes(new TypedValue().data, new int[]{R.attr.dialogRectRipple});
            this.itemView.setBackground(obtainStyledAttributes.getDrawable(0));
            obtainStyledAttributes.recycle();
        }
    }
}
