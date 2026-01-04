import java.util.HashMap;
import java.util.Map;

public final class Memory
{
    private static final Map<String,Integer> table = new HashMap<>(); //HashMap to store id and values

    private static String lower(String id)
    {
        return id.toLowerCase(); //make id non case sensitive
    }

    //gets value from id
    public static int getVal(String id)
    {
        String key = lower(id); //ensures non case sensitivity
        //if id is not found, return 0
        if(!table.containsKey(key))
        {
            return 0;
        }
        return table.get(key);
    }

    //sets value to id in table
    public static void set(String id, int value)
    {
        String key = lower(id);
        table.put(key, value);
    }
}
