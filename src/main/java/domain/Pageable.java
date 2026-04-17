package domain;

/**
 * Definește informațiile necesare pentru a cere o pagina de date
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) throw new IllegalArgumentException("Page number must be non-negative.");
        if (pageSize <= 0) throw new IllegalArgumentException("Page size must be positive.");
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }


    public int getOffset() {
        return pageNumber * pageSize;
    }
}