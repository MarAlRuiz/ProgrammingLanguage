public final class ParseTree {
    private final ProgramNode root; //root node is always program
    //setting root node
    public ParseTree(ProgramNode root)
    {
        if(root == null) //if no program is passed throw exception
        {
            throw new IllegalArgumentException("Error: the root cannot be null");
        }
        this.root = root;
    }
    //whole program is executed upon root.execute()
    public void execute()
    {
        root.execute();
    }
}
