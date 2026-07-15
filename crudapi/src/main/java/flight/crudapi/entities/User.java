package flight.crudapi.entities;

public class User {
	private String firstName;
	private String lastName;
	private String gender;
	
	private String date;
	private String nationality;
	
	
	public User(String firstName, String lastName, String gender, String date, String nationality ) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.gender = gender;
		this.date = date;
		this.nationality = nationality;
	}
	
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) { 
		this.firstName = firstName;
	}
    public String getLastName() { 
    	return lastName; 
    }
    public void setLastName(String lastName) { 
    	this.lastName = lastName; 
    }
    public String getGender() { 
    	return gender; 
    }
    public void setGender(String gender) { 
    	this.gender = gender; 
    }
    public String getDate() { 
    	return date; 
    }
    public void setDate(String date) { 
    	this.date = date; 
    }
    public String getNationality() {
    	return nationality; 
    }
    public void setNationality(String nationality) {
    	this.nationality = nationality; 
    }
}
