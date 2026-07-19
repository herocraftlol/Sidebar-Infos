package com.tututte.sidebar;

import java.util.List;

/**
 * Représente un affichage de sidebar (titre + lignes), qu'il s'agisse du layout
 * par défaut (racine de config.yml) ou d'un layout nommé sous "layouts:".
 */
public class Layout {

    private final String title;
    private final List<String> lines;

    public Layout(String title, List<String> lines) {
        this.title = title;
        this.lines = lines;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getLines() {
        return lines;
    }
}
