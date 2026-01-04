public final class IdNode extends FactorNode
{
    private final String id; //id name

    public IdNode(String id)
    {
        this.id = id;
    }

    @Override public int evaluate()
    {
        return Memory.getVal(id); //returns value of id
    }
}
