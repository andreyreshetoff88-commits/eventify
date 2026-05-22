package com.skillbox.eventify.domain.model;

public record PageRequest(int page, int size, String sortBy, SortDirection direction) {
    public int getOffset() {
        return page * size;
    }

    public String getSortBy() {
        return sortBy;
    }

    public SortDirection getDirection() {
        return direction;
    }

    public int getSize() {
        return size;
    }

    public int getPage() {
        return page;
    }
}
