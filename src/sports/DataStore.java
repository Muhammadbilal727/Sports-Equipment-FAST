package sports;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static DataStore instance;

    private List<User> users;
    private List<Equipment> equipmentList;
    private List<BorrowRecord> borrowRecords;

    private DataStore() {
        users = new ArrayList<>();
        equipmentList = new ArrayList<>();
        borrowRecords = new ArrayList<>();
        seedData();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private void seedData() {
        // Default users
        users.add(new User("admin", "admin123", "admin", "System Admin"));
        users.add(new User("sportshead", "head123", "sportshead", "Coach Tariq"));
        users.add(new User("teacher1", "teach123", "teacher", "Sir Ahmed"));
        users.add(new User("student1", "stu123", "student", "Abdul Rahman"));
        users.add(new User("student2", "stu456", "student", "Muhammad Bilal"));

        // Default equipment
        equipmentList.add(new Equipment("Football", "Ball", 5));
        equipmentList.add(new Equipment("Cricket Bat", "Bat", 3));
        equipmentList.add(new Equipment("Badminton Racket", "Racket", 4));
        equipmentList.add(new Equipment("Basketball", "Ball", 2));
        equipmentList.add(new Equipment("Volleyball", "Ball", 3));
        equipmentList.add(new Equipment("Table Tennis Bat", "Bat", 6));
    }

    public User authenticate(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password))
                return u;
        }
        return null;
    }

    public List<User> getUsers()                    { return users; }
    public List<Equipment> getEquipmentList()       { return equipmentList; }
    public List<BorrowRecord> getBorrowRecords()    { return borrowRecords; }

    public Equipment findEquipmentById(int id) {
        for (Equipment e : equipmentList) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public List<BorrowRecord> getActiveRecordsByUser(String username) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : borrowRecords) {
            if (r.getUsername().equals(username) && !r.isReturned())
                result.add(r);
        }
        return result;
    }

    public void addEquipment(Equipment e)       { equipmentList.add(e); }
    public void addBorrowRecord(BorrowRecord r) { borrowRecords.add(r); }
    public void addUser(User u)                 { users.add(u); }

    public boolean removeEquipment(int id) {
        return equipmentList.removeIf(e -> e.getId() == id);
    }

    public boolean removeUser(String username) {
        return users.removeIf(u -> u.getUsername().equals(username));
    }
}