package com.airtribe.meditrack.interfaces;

/**
 * Marks an entity that can be matched against a search keyword.
 */
public interface Searchable {

    /**
     * @param keyword text to match against this entity
     * @return true if the entity matches the keyword
     */
    boolean matches(String keyword);

    /**
     * Default helper that treats a null keyword as "match everything".
     *
     * @param keyword search text
     * @return true if keyword is empty or {@link #matches(String)} succeeds
     */
    default boolean matchesOrEmpty(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        return matches(keyword.trim());
    }
}
