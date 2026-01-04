public final class BinaryExpressionNode extends ExpressionNode
{
    private final ExpressionNode left; //left side of expression
    private final TokenTypes op; //Plus Minus
    private final TermNode right; //right side of expression

    //BinaryExpressionNode constructor
    public BinaryExpressionNode(ExpressionNode left, TokenTypes op, TermNode right)
    {
        //handles when a node or operator is null
        if(left == null)
            throw new IllegalArgumentException("left child is null");
        if(op == null)
            throw new IllegalArgumentException("cannot have null operator");
        if(right == null)
            throw new IllegalArgumentException("right child is null");

        this.left = left;
        this.op = op;
        this.right = right;
    }

    //Overrides evaluate. Evaluates children first then + or -
    @Override public int evaluate()
    {
        int leftVal = left.evaluate(); //value of left child
        int rightVal = right.evaluate(); //value of right child
        switch (op)
        {
            case PLUS:  return leftVal + rightVal; //add left and right
            case MINUS: return leftVal - rightVal; //subtract left and right
            default: throw new IllegalStateException("Error: expected + or -, instead got " + op);
        }
    }
}
