public final class BinaryTermNode extends TermNode
{
    private final TermNode left; //left side of term
    private final TokenTypes op; //Multi Div
    private final FactorNode right; //right side of term

    //Constructor of BinaryTermNode
    public BinaryTermNode(TermNode left, TokenTypes op, FactorNode right)
    {
        this.left = left;
        this.op = op;
        this.right = right;
    }

    //Overrides evaluate. Evaluates children first then * or /
    @Override public int evaluate()
    {
        int leftVal = left.evaluate();
        int rightVal = right.evaluate();
        switch (op)
        {
            case MULTI: return leftVal * rightVal; //multiplies left value by right value
            case DIV:   return leftVal / rightVal; //divides left value by right value
            default: throw new IllegalStateException("Error: expected * or /, instead got " + op); //incorrect operator
        }
    }
}
