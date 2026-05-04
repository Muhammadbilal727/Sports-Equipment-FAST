package sports;

import java.time.LocalDate;

public class BorrowRecord {
    private static int counter = 1;
    private int id;
    private String username;
    private int equipmentId;
    private String equipmentName;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private boolean returned;
    private boolean damaged;

    public BorrowRecord(String username, int equipmentId, String equipmentName) {
        this.id = counter++;
        this.username = username;
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.borrowDate = LocalDate.now();
        this.returnDate = null;
        this.returned = false;
        this.damaged = false;
    }

    public int getId()                  { return id; }
    public String getUsername()         { return username; }
    public int getEquipmentId()         { return equipmentId; }
    public String getEquipmentName()    { return equipmentName; }
    public LocalDate getBorrowDate()    { return borrowDate; }
    public LocalDate getReturnDate()    { return returnDate; }
    public boolean isReturned()         { return returned; }
    public boolean isDamaged()          { return damaged; }

    public void setReturned(boolean returned)   { this.returned = returned; }
    public void setReturnDate(LocalDate date)   { this.returnDate = date; }
    public void setDamaged(boolean damaged)     { this.damaged = damaged; }

    @Override
    public String toString() {
        return "Record#" + id + " | " + username + " | " + equipmentName +
                " | Borrowed: " + borrowDate +
                (returned ? " | Returned: " + returnDate : " | Not Returned") +
                (damaged ? " | DAMAGED" : "");
    }
}