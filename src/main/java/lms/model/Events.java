package lms.model;

/**
 * <p>This is a centralised repository for all events
 * which can be logged in a Record.</p>
 * 
 * @author Sam Joyce 041175029
 */
public enum Events {
	ITEM_ADDED		("Item added to system"),
	ITEM_REMOVED	("Item removed from system"),
	UPDATED			("Metadata updated"),
	CHECKED_OUT		("Checked out"),
	RETURNED		("Returned"),
	RENEWED			("Renewed"),
	LOST			("Lost"),
	DAMAGED			("Damaged");
	
	private final String label;
	
	Events(String label){
		this.label=label;
	}
	
	public String getLabel() {
		return label;
	}
	
	/**
	 * <p>Converts a string into an event.</p>
	 * 
	 * @param event	The string to be converted to an event.
	 * @return		The event.
	 */
	public static Events fromString(String event) {
		if ("Item added to system".equalsIgnoreCase(event)) {
			return ITEM_ADDED;
		} else if ("Item removed from system".equalsIgnoreCase(event)) {
			return ITEM_REMOVED;
		}else if ("Metadata updated".equalsIgnoreCase(event)) {
			return UPDATED;
		}else if ("Checked out".equalsIgnoreCase(event)) {
			return CHECKED_OUT;
		}else if ("Returned".equalsIgnoreCase(event)) {
			return RETURNED;
		}else if ("Renewed".equalsIgnoreCase(event)) {
			return RENEWED;
		}else if ("Lost".equalsIgnoreCase(event)) {
			return LOST;
		}else if ("Damaged".equalsIgnoreCase(event)) {
			return DAMAGED;
		} else return null;
	}
	
	@Override
	public String toString() {
		return label;
	}
}
