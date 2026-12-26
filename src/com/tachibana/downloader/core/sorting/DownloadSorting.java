package com.tachibana.downloader.core.sorting;

import com.tachibana.downloader.core.sorting.BaseSorting;
import com.tachibana.downloader.ui.main.DownloadItem;
import io.reactivex.annotations.SchedulerSupport;

/* loaded from: classes3.dex */
public class DownloadSorting extends BaseSorting {

    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    /* JADX WARN: Unknown enum class pattern. Please report as an issue! */
    public static abstract class SortingColumns implements BaseSorting.SortingColumnsInterface<DownloadItem> {
        public String name() { return toString(); }
        private static final /* synthetic */ SortingColumns[] $VALUES = $values();
        public static final SortingColumns category;
        public static final SortingColumns dateAdded;
        public static final SortingColumns name;
        public static final SortingColumns none;
        public static final SortingColumns size;

        private static /* synthetic */ SortingColumns[] $values() {
            return new SortingColumns[]{none, name, size, dateAdded, category};
        }

        private SortingColumns(String $enum$name, int $enum$ordinal) {
        }

        public static SortingColumns valueOf(String name2) {
            for (SortingColumns c : values()) {
                if (c.name().equals(name2)) { return c; }
            }
            throw new IllegalArgumentException(name2);
        }

        public static SortingColumns[] values() {
            return (SortingColumns[]) $VALUES.clone();
        }

        /* renamed from: com.tachibana.downloader.core.sorting.DownloadSorting$SortingColumns$1, reason: invalid class name */
        static class AnonymousClass1 extends SortingColumns {
            @Override // com.tachibana.downloader.core.sorting.BaseSorting.SortingColumnsInterface
            public int compare(DownloadItem item1, DownloadItem item2, BaseSorting.Direction direction) {
                return 0;
            }

            private AnonymousClass1(String $enum$name, int $enum$ordinal) {
                super($enum$name, $enum$ordinal);
            }
        }

        static {
            none = new AnonymousClass1("none", 0);
            name = new AnonymousClass2("name", 1);
            size = new AnonymousClass3("size", 2);
            dateAdded = new AnonymousClass4("dateAdded", 3);
            category = new AnonymousClass5("category", 4);
        }

        /* renamed from: com.tachibana.downloader.core.sorting.DownloadSorting$SortingColumns$2, reason: invalid class name */
        static class AnonymousClass2 extends SortingColumns {
            private AnonymousClass2(String $enum$name, int $enum$ordinal) {
                super($enum$name, $enum$ordinal);
            }

            @Override // com.tachibana.downloader.core.sorting.BaseSorting.SortingColumnsInterface
            public int compare(DownloadItem item1, DownloadItem item2, BaseSorting.Direction direction) {
                if (direction == BaseSorting.Direction.ASC) {
                    return item1.info.fileName.compareTo(item2.info.fileName);
                }
                return item2.info.fileName.compareTo(item1.info.fileName);
            }
        }

        /* renamed from: com.tachibana.downloader.core.sorting.DownloadSorting$SortingColumns$3, reason: invalid class name */
        static class AnonymousClass3 extends SortingColumns {
            private AnonymousClass3(String $enum$name, int $enum$ordinal) {
                super($enum$name, $enum$ordinal);
            }

            @Override // com.tachibana.downloader.core.sorting.BaseSorting.SortingColumnsInterface
            public int compare(DownloadItem item1, DownloadItem item2, BaseSorting.Direction direction) {
                if (direction == BaseSorting.Direction.ASC) {
                    return Long.compare(item1.info.totalBytes, item2.info.totalBytes);
                }
                return Long.compare(item2.info.totalBytes, item1.info.totalBytes);
            }
        }

        /* renamed from: com.tachibana.downloader.core.sorting.DownloadSorting$SortingColumns$4, reason: invalid class name */
        static class AnonymousClass4 extends SortingColumns {
            private AnonymousClass4(String $enum$name, int $enum$ordinal) {
                super($enum$name, $enum$ordinal);
            }

            @Override // com.tachibana.downloader.core.sorting.BaseSorting.SortingColumnsInterface
            public int compare(DownloadItem item1, DownloadItem item2, BaseSorting.Direction direction) {
                if (direction == BaseSorting.Direction.ASC) {
                    return Long.compare(item1.info.dateAdded, item2.info.dateAdded);
                }
                return Long.compare(item2.info.dateAdded, item1.info.dateAdded);
            }
        }

        /* renamed from: com.tachibana.downloader.core.sorting.DownloadSorting$SortingColumns$5, reason: invalid class name */
        static class AnonymousClass5 extends SortingColumns {
            private AnonymousClass5(String $enum$name, int $enum$ordinal) {
                super($enum$name, $enum$ordinal);
            }

            @Override // com.tachibana.downloader.core.sorting.BaseSorting.SortingColumnsInterface
            public int compare(DownloadItem item1, DownloadItem item2, BaseSorting.Direction direction) {
                if (direction == BaseSorting.Direction.ASC) {
                    return item1.info.mimeType.compareTo(item2.info.mimeType);
                }
                return item2.info.mimeType.compareTo(item1.info.mimeType);
            }
        }

        public static SortingColumns fromValue(String value) {
            for (SortingColumns sortingColumns : (SortingColumns[]) SortingColumns.class.getEnumConstants()) {
                if (sortingColumns.toString().equalsIgnoreCase(value)) {
                    return sortingColumns;
                }
            }
            return none;
        }
    }

    public DownloadSorting(SortingColumns columnName, BaseSorting.Direction direction) {
        super(columnName.name(), direction);
    }
}
