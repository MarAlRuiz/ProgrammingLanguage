import java.util.ArrayList;
import java.util.List;

public final class Parser
{
    private final LexicalAnalyzer lex;
    private Token look; //look-ahead token

    public Parser(LexicalAnalyzer lex) //Parser Constructor
    {
        this.lex = lex;
        nextToken(); //sets up lookahead token
    }

    //sets next token to look
    private void nextToken()
    {
        look = lex.getToken();
    }

    private void error(String msg) //displays error message, showing row and col of error
    {
        throw new RuntimeException(msg + " at row " + look.getRowPos() + ", col " + look.getColPos());
    }

    //checks if current token matches expected token
    private Token match(TokenTypes t)
    {
        if(look.getType() != t) //if expected token does not match passed token, throw error
        {
            error("Expected " + t + ", found " + look.getType());
        }
        //returns consumed token
        Token consumed = look;
        nextToken();
        return consumed;
    }

    //program non terminal
    private ProgramNode program()
    {
        List<StmtNode> stmts = stmtList(); //parses the statement list
        return new ProgramNode(stmts); //wraps list in ProgramNode
    }

    //returns list of statements
    private List<StmtNode> stmtListUntil(TokenTypes stop)
    {
        List<StmtNode> list = new ArrayList<>(); //list to hold statements

        //while not at the end of string
        while(look.getType() != stop && look.getType() != TokenTypes.EOS)
        {
            //if at EOL, continue
            if(look.getType() == TokenTypes.EOL)
            {
                match(TokenTypes.EOL);
                continue;
            }
            StmtNode stmt = statement(); //parses statement
            list.add(stmt); //adds statement to list
        }
        return list;
    }

    private List<StmtNode> stmtList()
    {
        return stmtListUntil(TokenTypes.EOS);
    }

    private ProgramNode stmtBlock()
    {
        match(TokenTypes.INDENT);
        List<StmtNode> stmts = stmtListUntil(TokenTypes.DEDENT); //parse statements until dedent
        match(TokenTypes.DEDENT);
        return new ProgramNode(stmts); //wraps list in ProgramNode
    }

    //statement non terminal
    private StmtNode statement()
    {
        switch(look.getType())
        {
            case LET: //let statement
                return assnStmt();
            case DISPLAY: //display statement
                return displayStmt();
            case INPUT: //input statement
                return inputStmt();
            case IF: //if statement
                return ifStmt();
            case WHILE: //while statement
                return whileStmt();
            case FOR: //for statement
                return forStmt();
            default:
                error("Error: Expected statement (let, display, input, if, while, or for)");
                return null;
        }
    }

    //assignment statement non terminil
    private StmtNode assnStmt()
    {
        match(TokenTypes.LET); //consume let
        Token idToken = match(TokenTypes.ID);
        String id = idToken.getLexeme(); //identifier name

        match(TokenTypes.ASSIGN);

        ExpressionNode expr = arithmeticExpression(); //parses expression

        if(look.getType() == TokenTypes.EOL)
        {
            match(TokenTypes.EOL);
        }
        else if(look.getType() != TokenTypes.EOS && look.getType() != TokenTypes.DEDENT)
        {
            error("Error: Expected EOL after assignment");
        }

        return new AssnStmtNode(id, expr);
    }

    //display statement non terminal
    private StmtNode displayStmt()
    {
        match(TokenTypes.DISPLAY); //consume display
        Token idToken = match(TokenTypes.ID);
        String id = idToken.getLexeme(); //identifier name

        //expects EOL at end of display unless at EOS
        if(look.getType() == TokenTypes.EOL)
        {
            match(TokenTypes.EOL); //consume EOL
        }
        else if(look.getType() != TokenTypes.EOS && look.getType() != TokenTypes.DEDENT)
        {
            error("Error: Expected EOL after display");
        }
        return new DisplayStmtNode(id); //retuns display statement node
    }

    //input statement non terminal
    private StmtNode inputStmt()
    {
        match(TokenTypes.INPUT); //consume input
        Token idToken = match(TokenTypes.ID);
        String id = idToken.getLexeme(); //identifier name

        //expects EOL at end of input unless EOS
        if(look.getType() == TokenTypes.EOL)
        {
            match(TokenTypes.EOL); //consume EOL
        }
        else if(look.getType() != TokenTypes.EOS && look.getType() != TokenTypes.DEDENT)
        {
            error("Error: Expected EOL after input");
        }

        return new InputStmtNode(id); //returns input statement node
    }

    //if statement non terminal
    private StmtNode ifStmt()
    {
        match(TokenTypes.IF); //consume if token

        BooleanExpressionNode cond = booleanExpression(); //parse condition


        match(TokenTypes.COLON); //expects and consumes :
        match(TokenTypes.EOL);   //EOL after condition

        ProgramNode ifBlock = stmtBlock(); //block for if

        //list of elif parts
        List<IfStmtNode.ElifPart> elifParts = new ArrayList<>();

        while(look.getType() == TokenTypes.ELIF)
        {
            match(TokenTypes.ELIF);
            BooleanExpressionNode elifCond = booleanExpression(); //parse elif condition
            match(TokenTypes.COLON); //consume :
            match(TokenTypes.EOL);
            ProgramNode elifBlock = stmtBlock(); //elif block
            elifParts.add(new IfStmtNode.ElifPart(elifCond, elifBlock)); //add elif part to list
        }

        ProgramNode elseBlock = null;
        //if else part exists
        if(look.getType() == TokenTypes.ELSE)
        {
            match(TokenTypes.ELSE);  //consume else
            match(TokenTypes.COLON); //expect and consume :
            match(TokenTypes.EOL);   
            elseBlock = stmtBlock(); //else block
        }
        return new IfStmtNode(cond, ifBlock, elifParts, elseBlock);
    }

    private StmtNode whileStmt()
    {
        match(TokenTypes.WHILE); //consume while

        BooleanExpressionNode cond = booleanExpression(); //parse condition

        match(TokenTypes.COLON);
        match(TokenTypes.EOL);

        ProgramNode body = stmtBlock(); //parse loop body

        return new WhileStmtNode(cond, body);
    }

    private StmtNode forStmt()
    {
        match(TokenTypes.FOR); //consume for

        Token idToken = match(TokenTypes.ID); //loop variable
        String id = idToken.getLexeme(); //get variable name

        match(TokenTypes.IN); //expect and consume in

        ExpressionNode startExpr = arithmeticExpression(); //artithmetic expression for start of range
        ExpressionNode endExpr = arithmeticExpression();   //artithmetic expression for end of range

        match(TokenTypes.COLON);
        match(TokenTypes.EOL);

        ProgramNode body = stmtBlock(); //parse loop body

        return new ForStmtNode(id, startExpr, endExpr, body);
    }

    private BooleanExpressionNode booleanExpression()
    {
        ExpressionNode left = arithmeticExpression(); //first arithmetic expression

        TokenTypes rela = look.getType();
        //expects relational operator
        switch(rela)
        {
            case LT:
            case LE:
            case GT:
            case GE:
            case EQ:
            case NE:
                match(rela); //consume relational op
                break;
            default:
                error("Error: Expected relational operator (<, <=, >, >=, =, or /=)");
        }

        ExpressionNode right = arithmeticExpression(); //second arithmetic expression

        return new BooleanExpressionNode(left, rela, right);
    }

    //expression non terminal
    private ExpressionNode arithmeticExpression()
    {
        TermNode leftTerm = term(); //parses the first term
        return expressionPrime(leftTerm);
    }

    private ExpressionNode expressionPrime(ExpressionNode left)
    {
        if(look.getType() == TokenTypes.PLUS)
        {
            match(TokenTypes.PLUS); //consumes the + token
            TermNode t = term(); //parse next term
            ExpressionNode folded = new BinaryExpressionNode(left, TokenTypes.PLUS, t);
            return expressionPrime(folded);
        }
        else if(look.getType() == TokenTypes.MINUS)
        {
            match(TokenTypes.MINUS); //consumes -
            TermNode t = term(); //parse next term
            ExpressionNode folded = new BinaryExpressionNode(left, TokenTypes.MINUS, t);
            return expressionPrime(folded);
        }
        else
        {
            return left;
        }
    }

    //term non terminal
    private TermNode term()
    {
        FactorNode leftFactor = factor(); //parse first factor
        return termPrime(leftFactor);
    }

    private TermNode termPrime(TermNode left)
    {
        if(look.getType() == TokenTypes.MULTI)
        {
            match(TokenTypes.MULTI); //consume *
            FactorNode f = factor(); //parse next factor
            TermNode folded = new BinaryTermNode(left, TokenTypes.MULTI, f);
            return termPrime(folded);
        }
        else if(look.getType() == TokenTypes.DIV)
        {
            match(TokenTypes.DIV); //consume /
            FactorNode f = factor(); //parses next factor
            TermNode folded = new BinaryTermNode(left, TokenTypes.DIV, f);
            return termPrime(folded);
        }
        else
        {
            return left;
        }
    }

    //factor non terminal
    private FactorNode factor()
    {
        switch(look.getType())
        {
            case LEFTPAR: // case: (
            {
                match(TokenTypes.LEFTPAR); //consume (
                ExpressionNode inner = arithmeticExpression(); //parse inner
                match(TokenTypes.RIGHTPAR); //consume )
                return new ParenFactorNode(inner); //wraps inner expression 
            }
            case MINUS: //case: -
            {
                match(TokenTypes.MINUS);
                ExpressionNode inner = factor(); //factor/expression to negate
                return new NegFactor(inner); //wraps expression with negative
            }
            case INTLIT: //case: int lit
            {
                return numberNode();
            }
            case ID: //case: id
            {
                Token t = match(TokenTypes.ID); //consume identifier
                String name = t.getLexeme(); //id name
                return new IdNode(name); //identifier node
            }
            default:
                error("Error: Expected '(', '-', INTLIT, or ID"); //invalid operator
                return null;
        }
    }

    //parse an int lit and returns its node
    private IntLiteralNode numberNode()
    {
        Token t = match(TokenTypes.INTLIT);
        int value = Integer.parseInt(t.getLexeme()); //converting to int
        return new IntLiteralNode(value); //leaf node
    }

    //Builds parse tree
    public ParseTree parseTree()
    {
        ProgramNode program = program(); //start symbol is always program
        match(TokenTypes.EOS); //will expect EOS to end
        return new ParseTree(program);
    }
}