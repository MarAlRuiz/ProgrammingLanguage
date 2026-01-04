import java.util.List;

public final class IfStmtNode implements StmtNode
{
    private final BooleanExpressionNode ifCond; //the condition for if statement
    private final ProgramNode ifBlock; //block for if
    private final List<ElifPart> elifParts; //list that holds all elif parts
    private final ProgramNode elseBlock; //optional else block

    public IfStmtNode(BooleanExpressionNode ifCond, ProgramNode ifBlock, List<ElifPart> elifParts, ProgramNode elseBlock)
    {
        //safety checks
        if(ifCond == null)
        {
            throw new IllegalArgumentException("if condition cannot be null");
        }
        if(ifBlock == null)
        {
            throw new IllegalArgumentException("if block cannot be null");
        }
        if(elifParts == null)
        {
            throw new IllegalArgumentException("elif parts list cannot be null");
        }
        this.ifCond = ifCond;
        this.ifBlock = ifBlock;
        this.elifParts = elifParts;
        this.elseBlock = elseBlock;
    }

    @Override
    public void execute()
    {
        //if true execute if block
        if(ifCond.evaluate() != 0)
        {
            ifBlock.execute();
            return;
        }

        //will check each elif in order until one is true
        for(ElifPart part : elifParts)
        {
            if(part.cond.evaluate() != 0)
            {
                part.block.execute();
                return;
            }
        }

        //if none above were true execute else block
        if(elseBlock != null)
        {
            elseBlock.execute();
        }
    }

    //nested class to act as a struct for elif parts
    public static final class ElifPart
    {
        public final BooleanExpressionNode cond;
        public final ProgramNode block;

        //constructor for elif part must include condition and block
        public ElifPart(BooleanExpressionNode cond, ProgramNode block)
        {
            //ensures cond and block != null
            if(cond == null)
            {
                throw new IllegalArgumentException("elif condition cannot be null");
            }
            if(block == null)
            {
                throw new IllegalArgumentException("elif block cannot be null");
            }
            this.cond = cond;
            this.block = block;
        }
    }
}
