abstract class Person {
    private String id;
    private String name;
    private String email;
    private String phone;
    
    public Person(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
    // Encapsulation - Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    
    // Abstract method - must be implemented by child classes
    public abstract String getRole();
    public abstract String toFileString();
}

class Passenger extends Person {
    private String passportNumber;
    
    public Passenger(String id, String name, String email, String phone, String passportNumber) {
        super(id, name, email, phone);
        this.passportNumber = passportNumber;
    }
    
    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }
    
    @Override
    public String getRole() {
        return "Passenger";
    }
    
    @Override
    public String toFileString() {
        return getId() + "," + getName() + "," + getEmail() + "," + 
               getPhone() + "," + passportNumber;
    }
    
    public static Passenger fromFileString(String line) {
        String[] parts = line.split(",");
        return new Passenger(parts[0], parts[1], parts[2], parts[3], parts[4]);
    }
}

class Admin extends Person {
    private String department;
    
    public Admin(String id, String name, String email, String phone, String department) {
        super(id, name, email, phone);
        this.department = department;
    }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    @Override
    public String getRole() {
        return "Admin";
    }
    
    @Override
    public String toFileString() {
        return getId() + "," + getName() + "," + getEmail() + "," + 
               getPhone() + "," + department;
    }
}