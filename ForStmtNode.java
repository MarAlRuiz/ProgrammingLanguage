public final class ForStmtNode implements StmtNode
{
    private final String id; //variable in loop
    private final ExpressionNode startExpr; //start of range
    private final ExpressionNode endExpr; //end of range
    private final ProgramNode body; //loop body

    //constructor for for loop must include loop variable 2 expressions for start and end and body
    public ForStmtNode(String id, ExpressionNode startExpr, ExpressionNode endExpr, ProgramNode body)
    {
        //safety check
        if(id == null)
        {
            throw new IllegalArgumentException("loop variable name cannot be null");
        }
        if(startExpr == null)
        {
            throw new IllegalArgumentException("start expression cannot be null");
        }
        if(endExpr == null)
        {
            throw new IllegalArgumentException("end expression cannot be null");
        }
        if(body == null)
        {
            throw new IllegalArgumentException("for body cannot be null");
        }
        this.id = id;
        this.startExpr = startExpr;
        this.endExpr = endExpr;
        this.body = body;
    }

    @Override
    public void execute()
    {
        int start = startExpr.evaluate();
        int end = endExpr.evaluate();

        //execute loop using start and end range
        for(int i = start; i <= end; i++)
        {
            Memory.set(id, i); //update loop variable in memory
            body.execute(); //execute the body after updating variable
        }
    }
}
