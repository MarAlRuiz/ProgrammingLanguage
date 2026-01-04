public class BooleanExpressionNode implements Node
{
    private final ExpressionNode left;
    private final ExpressionNode right;
    private final TokenTypes op;

    //constructor
    public BooleanExpressionNode(ExpressionNode left, TokenTypes op, ExpressionNode right)
    {
        //safety check 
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

    @Override
    public int evaluate()
    {
        int leftVal = left.evaluate(); //evalutes left child first
        int rightVal = right.evaluate(); //evalutes right child second
        boolean result;
        switch (op)
        {
            case LT:
                result = leftVal < rightVal;
                break;
            case LE:
                result = leftVal <= rightVal;
                break;
            case GT:
                result = leftVal > rightVal;
                break;
            case GE:
                result = leftVal >= rightVal;
                break;
            case EQ:
                result = leftVal == rightVal;
                break;
            case NE:
                result = leftVal != rightVal;
                break;
            default:
                throw new IllegalStateException("Error: expected a boolean operator, instead got " + op);
        }
        return result ? 1 : 0; //returns 1 for true and 0 for false
    }
}
