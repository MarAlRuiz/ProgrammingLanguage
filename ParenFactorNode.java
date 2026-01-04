public final class ParenFactorNode extends FactorNode
{
    private final ExpressionNode inner; //expression within the paranthesis
    public ParenFactorNode(ExpressionNode inner)
    {
        this.inner = inner;
    }
    //returns the result of the inner expression
    @Override public int evaluate()
    {
        return inner.evaluate();
    }
}
