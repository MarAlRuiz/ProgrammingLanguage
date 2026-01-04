public final class WhileStmtNode implements StmtNode
{
    private final BooleanExpressionNode cond; //condition for while loop
    private final ProgramNode body; //loop body

    public WhileStmtNode(BooleanExpressionNode cond, ProgramNode body)
    {
        //while loop must have condition and body
        if(cond == null)
        {
            throw new IllegalArgumentException("while condition cannot be null");
        }
        if(body == null)
        {
            throw new IllegalArgumentException("while body cannot be null");
        }
        this.cond = cond;
        this.body = body;
    }

    @Override
    public void execute()
    {
        //while condition is true keep executing body
        while(cond.evaluate() != 0)
        {
            body.execute();
        }
    }
}
