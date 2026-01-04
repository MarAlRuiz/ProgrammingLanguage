import java.util.List;

public final class ProgramNode
{
    private final List<StmtNode> stmts; //list of statements in program

    public ProgramNode(List<StmtNode> stmts) //accepts list of statements
    {
        this.stmts = stmts;
    }

    public void execute() //executes each statement
    {
        //iterate through statements and execute all
        for(StmtNode stmt : stmts)
        {
            stmt.execute(); //executes statement
        }
    }
}
