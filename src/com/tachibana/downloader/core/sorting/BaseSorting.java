package com.tachibana.downloader.core.sorting;

/* loaded from: classes3.dex */
public class BaseSorting {
    private final String columnName;
    private final Direction direction;

    public interface SortingColumnsInterface<F> {
        int compare(F item1, F item2, Direction direction);

        String name();
    }

    public enum Direction {
        ASC,
        DESC;

        public static Direction fromValue(String value) {
            for (Direction direction : (Direction[]) Direction.class.getEnumConstants()) {
                if (direction.toString().equalsIgnoreCase(value)) {
                    return direction;
                }
            }
            return ASC;
        }
    }

    public BaseSorting(String columnName, Direction direction) {
        this.direction = direction;
        this.columnName = columnName;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public String getColumnName() {
        return this.columnName;
    }

    public String toString() {
        return "BaseSorting{direction=" + this.direction + ", columnName='" + this.columnName + "'}";
    }
}
