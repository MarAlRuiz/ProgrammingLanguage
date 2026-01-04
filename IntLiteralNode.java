public final class IntLiteralNode extends FactorNode
{
    private final int value;
    //sets value to node
    public IntLiteralNode(int value)
    {
        this.value = value;
    }
    //simply returns value
    @Override public int evaluate()
    {
        return value;
    }
}
