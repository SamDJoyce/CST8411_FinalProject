package lms.model;

/**
 * Contains and defines the allowed user roles
 * for the system. Includes methods to validate
 * actions against roles.
 * 
 * @author Sam Joyce 041175029
 */
public enum Role {
	VISITOR("visitor",0),
	REGISTERED("registered",1),
	EMPLOYEE("employee",2),
	ADMIN("admin",3);
	
	private final String name;
	private final int level;
	
	Role(String name,
		 int    level){
		this.name = name;
		this.level = level;
	}
	
	/**
	 * @return 	true if a user is a VISITOR
	 * 			or less. This will always be true.
	 */
	public Boolean canView() {
		return level >= VISITOR.level;
	}
	
	/**
	 * REGISTERED users can view/Search the catalog and
	 * checkout items.
	 * 
	 * @return	true if a user is at least REGISTERED.
	 */
	public Boolean canCheckout() {
		return level >= REGISTERED.level;
	}
	

	/**
	 * EMPLOYEEs can view and checkout books,
	 * and add/Edit/Delete items and records.
	 * 
	 * @return true if a user is at least an EMPLOYEE.
	 */
	public Boolean canModify() {
		return level >= EMPLOYEE.level;
	}
	
	// Full system access
	/**
	 * ADMINs have full system access.
	 * 
	 * @return true if the user is an ADMIN.
	 */
	public Boolean isAdmin() {
		return this == ADMIN;
	}
	
	public String getName() {
		return this.name;
	}
	
	// Return access level
	public int getLevel() {
		return this.level;
	}
	
	// A slightly different way to check a user's
	// system access level
	public Boolean hasAtLeast(Role thisLevel) {
		return this.level >= thisLevel.level;
	}
	
	@Override
	public String toString() {
		return this.name;
	}
	
	/**
	 * Create a User Role object from an integer
	 * 
	 * @param  level	An integer from 0 to 3
	 * 					representing the user's role.
	 * @return			The Role which corresponds to
	 * 					the integer level.
	 */
	public static Role fromLevel (int level) {
		for (Role r : Role.values()) {
			if (r.getLevel() == level) {
				return r;
			}
		}
		return VISITOR;
	}
	
	/**
	 * Create a User Role object from a string
	 * 
	 * @param name		A String representation of
	 * 					the user's Role.
	 * @return			The corresponding Role
	 */
	public static Role fromString(String name) {
		for (Role r : Role.values()) {
			if (r.getName()
				.equalsIgnoreCase(name)
			){
				return r;
			}
		}
		return VISITOR;
	}
	
}
