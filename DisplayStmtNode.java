public final class DisplayStmtNode implements StmtNode
{
    private final String id; //id to display

    public DisplayStmtNode(String id)
    {
        this.id = id;
    }
    
    @Override public void execute() //gets value from memory and prints
    {
        int value = Memory.getVal(id);
        System.out.println(value);
    }
}
