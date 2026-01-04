public final class NegFactor extends FactorNode
{
    private final ExpressionNode inner; //inner expression whose evaluation will be negated
    public NegFactor(ExpressionNode inner)
    {
        this.inner = inner;
    }
    //returns negative value of the inner expression 
    @Override public int evaluate()
    {
        return -inner.evaluate();
    }
}
