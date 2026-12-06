package airtribe.projects.task_manager.service;

import airtribe.projects.task_manager.model.Priority;

import java.util.ArrayList;
import java.util.List;

// Describes what the caller wants. Every part is optional.
public class TaskQuery {

    private final List<TaskFilter> filters;
    private final TaskFilter searchFilter;   // null if no search
    private final SortStrategy sortStrategy; // null if no sorting
    private final Integer page;              // null if not set
    private final Integer pageSize;          // null if not set

    private TaskQuery(Builder builder) {
        this.filters = builder.filters;
        this.searchFilter = builder.searchFilter;
        this.sortStrategy = builder.sortStrategy;
        this.page = builder.page;
        this.pageSize = builder.pageSize;
    }

    public List<TaskFilter> getFilters() {
        return filters;
    }

    public TaskFilter getSearchFilter() {
        return searchFilter;
    }

    public SortStrategy getSortStrategy() {
        return sortStrategy;
    }

    public Integer getPage() {
        return page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public static class Builder {
        private final List<TaskFilter> filters = new ArrayList<>();
        private TaskFilter searchFilter = null;
        private SortStrategy sortStrategy = null;
        private Integer page = null;
        private Integer pageSize = null;

        public Builder completed(boolean completed) {
            filters.add(new CompletedFilter(completed));
            return this;
        }

        public Builder priority(Priority priority) {
            filters.add(new PriorityFilter(priority));
            return this;
        }

        // A blank search text means "no search".
        public Builder search(String text) {
            if (text != null && !text.trim().isEmpty()) {
                searchFilter = new SearchFilter(text.trim());
            }
            return this;
        }

        public Builder sortBy(SortStrategy sortStrategy) {
            this.sortStrategy = sortStrategy;
            return this;
        }

        public Builder page(int page) {
            this.page = page;
            return this;
        }

        public Builder pageSize(int pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public TaskQuery build() {
            return new TaskQuery(this);
        }
    }
}
