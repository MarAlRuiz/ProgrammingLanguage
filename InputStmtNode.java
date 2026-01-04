import java.util.Scanner;

public final class InputStmtNode implements StmtNode
{
    private final String id; //id that will hold input value
    private static final Scanner input = new Scanner(System.in);
    public InputStmtNode(String id)
    {
        this.id = id;
    }

    @Override public void execute()
    {
        String line = input.nextLine().trim();
        //tries reading int from input
        try
        {
            int value = Integer.parseInt(line); //parse input
            Memory.set(id, value); //saves value in memory
        }
        //if non int value entered, close program
        catch(NumberFormatException ex)
        {
            System.out.println("Error: "+ line + " is not a valid int.");
            System.exit(1); //exit program
        }
    }
}
