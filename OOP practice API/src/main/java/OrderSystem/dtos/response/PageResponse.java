package OrderSystem.dtos.response;

import java.util.List;

public class PageResponse<T>{
    private List<T> content;
    private long totalElements;
    private long totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    private int size;
    private int page;

    // constructor
    public PageResponse(List<T> content, long totalElements,int page, int size ) {
        this.content = content;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;

        this.totalPages = (int) Math.ceil((double) totalElements / size);
        // check if having next page or previous page
        this.hasNext = page < totalPages - 1;
        this.hasPrevious = page > 0;
    }
    // getter
    public int getSize() {return size;}
    public int getPage() {return page;}

}
