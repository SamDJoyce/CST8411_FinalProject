package lms.services;

import lms.model.User;
import lms.model.Record;

public interface CheckoutService {
	
	// Methods
	
	Record checkOut(Long itemId, User user);

    Record checkIn(Long itemId, User user);
    
	Record renew(Long itemId, User user);
}
