package domain;

import java.util.List;

/**
 * Reprezinta o pagina de rezultate, inclusiv conținutul
 */
public class Page<E> {
    private final List<E> content;
    private final int totalElements;
    private final int pageSize;

    public Page(List<E> content, int totalElements, int pageSize) {
        this.content = content;
        this.totalElements = totalElements;
        this.pageSize = pageSize;
    }

    public List<E> getContent() {
        return content;
    }

    public int getTotalElements() {
        return totalElements;
    }

    /**
     * Calculeaza numarul total de pagini
     */
    public int getTotalPages() {
        if (totalElements == 0) return 1;
        return (int) Math.ceil((double) totalElements / pageSize);
    }

    @Override
    public String toString() {
        return "Page{" +
                "content.size=" + content.size() +
                ", totalElements=" + totalElements +
                ", totalPages=" + getTotalPages() +
                '}';
    }
}