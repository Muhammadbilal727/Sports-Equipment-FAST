package sports;

public class Equipment {
    private static int counter = 1;
    private int id;
    private String name;
    private String category;
    private int totalQuantity;
    private int availableQuantity;
    private String condition; // "Good", "Damaged", "Under Repair"

    public Equipment(String name, String category, int quantity) {
        this.id = counter++;
        this.name = name;
        this.category = category;
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
        this.condition = "Good";
    }

    public int getId()                  { return id; }
    public String getName()             { return name; }
    public String getCategory()         { return category; }
    public int getTotalQuantity()       { return totalQuantity; }
    public int getAvailableQuantity()   { return availableQuantity; }
    public String getCondition()        { return condition; }

    public void setName(String name)            { this.name = name; }
    public void setCategory(String category)    { this.category = category; }
    public void setTotalQuantity(int q)         { this.totalQuantity = q; }
    public void setAvailableQuantity(int q)     { this.availableQuantity = q; }
    public void setCondition(String condition)  { this.condition = condition; }

    public boolean isAvailable() { return availableQuantity > 0; }

    @Override
    public String toString() { return name + " [" + category + "] - Available: " + availableQuantity; }
}