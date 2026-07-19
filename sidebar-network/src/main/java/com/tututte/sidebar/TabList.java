package com.tututte.sidebar;

import java.util.List;

/**
 * Représente un header/footer de tab list (par défaut ou lié à un layout de zone).
 */
public class TabList {

    private final List<String> header;
    private final List<String> footer;

    public TabList(List<String> header, List<String> footer) {
        this.header = header;
        this.footer = footer;
    }

    public List<String> getHeader() {
        return header;
    }

    public List<String> getFooter() {
        return footer;
    }
}
