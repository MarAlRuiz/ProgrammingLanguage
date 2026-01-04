public final class AssnStmtNode implements StmtNode
{
    private final String id;
    private final ExpressionNode expr;

    public AssnStmtNode(String id, ExpressionNode expr)
    {
        this.id = id;
        this.expr = expr;
    }

    @Override
    public void execute()
    {
        int result = expr.evaluate(); //evalues expression and saves it to result
        Memory.set(id, result); //saves result in memory
    }
}
