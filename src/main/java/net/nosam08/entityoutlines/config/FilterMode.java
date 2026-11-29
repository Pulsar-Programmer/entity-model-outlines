package net.nosam08.entityoutlines.config;

public enum FilterMode {
    /** Highlights/blocks entries that match the filter list (empty list = nothing excluded). */
    BLACKLIST,
    /** Only highlights/allows entries that match the filter list. */
    WHITELIST
}
