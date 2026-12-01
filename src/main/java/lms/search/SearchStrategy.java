package lms.search;

import java.util.List;
import lms.model.Record;

public interface SearchStrategy {

    List<Record> search(String searchTerm);
}