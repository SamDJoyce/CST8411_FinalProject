package lms.model;

/**
 * <p>Data Transfer Object to hold book info for the catalog list</p>
 * 
 * @author Sam Joyce 041175029
 */
public class BookSummary {

    private String isbn;
    private String title;
    private String author;
    private int countTotal;
    private int countAvailable;

    public BookSummary(String isbn, String title, String creator,int countAvailable, int countTotal) {
        this.isbn = isbn;
        this.title = title;
        this.author = creator;
        this.countAvailable = countAvailable;
        this.countTotal = countTotal;
    }

    public String getISBN() { 
    	return isbn;
    }
    public String getTitle() { 
    	return title;
    }
    public String getCreator() { 
    	return author;
    }
    public int getCountAvailable() {
    	return countAvailable;
    }
    public int getCountTotal() { 
    	return countTotal; 
    }

    @Override
    public String toString() {
        return String.format("%s: %s by %s (%d/%d copies available)", isbn, title, author,countAvailable, countTotal);
    }
}
