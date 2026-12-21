package com.adrian.infoservice.client.wikipedia;

import java.util.List;

public record WikipediaResponse(Query query) {

    public record Query(List<Page> pages) {
    }

    public record Page(
            String title,
            String extract,
            String fullurl,
            Thumbnail thumbnail,
            Integer index
    ) {
    }

    public record Thumbnail(String source) {
    }
}