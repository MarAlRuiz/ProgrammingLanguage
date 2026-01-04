import java.util.LinkedList;

public final class LexicalAnalyzer {
    private final String expression;
    private int index = 0;
    private int rowPos = 1;
    private int colPos = 1;
    private int indentLevel = 0; //current indentation level
    private final LinkedList<Token> indentQ = new LinkedList<>(); //queue that holds idents and dedents tokens
    private boolean startLine = true; //boolean if at starting line

    public LexicalAnalyzer(String expression) 
    {
        this.expression = expression;
    }

    private boolean end()
    {//Checks if at end of expression
        return index >= expression.length(); //if index is at or passed the end of expression return true
    }

    //Returns current char unless its at or passed the end
    private char currChar()
    {
        if(end())
        {
            return '\0'; //if at end return nothing
        }
        return expression.charAt(index); //else return the char at the index
    }

    private char resume() 
    {
        char curr = expression.charAt(index++);
        if(curr == '\n')//If at new line, reset column index back to 1 and increase row 
        { 
            rowPos++; 
            colPos = 1;
            startLine = true; //at start of new line
        }
        else
        {
            colPos++;
        }
        return curr;
    }

    private void skipSpace()
    {//While not at end and current character is whitespace except newline
        while(!end() && Character.isWhitespace(currChar()) && currChar() != '\n' && currChar() != '\t')
        {//If not at end and curr character is not empty or newline or tab, wont skip and will continue to switch case in getToken()
            resume();
        }
    }

    //returns the next token
    public Token getToken() 
    {
        if(!indentQ.isEmpty()) //must return idents and dedents first
        {
            return indentQ.removeFirst();
        }

        skipSpace();
        if(end())//if at end of expression generate EOS token
        {
            if(indentLevel > 0)
            {
                indentLevel--;
                return new Token(TokenTypes.DEDENT, "", rowPos, colPos);
            }
            return new Token(TokenTypes.EOS, "", rowPos, colPos);
        }

        if(startLine)
        {
            int indents = 0;
            
            while(!end() && currChar() == '\t') //counts indents at start of line
            {
                resume();
                indents++;
            }

            int diff = indents - indentLevel; //difference between current and previous indent level
            if(diff > 0) //if more indents than previous level
            {
                for(int i = 0; i < diff; i++) //for each extra indent add indent token to queue
                {
                    indentQ.add(new Token(TokenTypes.INDENT, "\t", rowPos, colPos));
                }
            }
            else if(diff < 0) //if less indents than previous level
            {
                diff = -diff;
                for(int i = 0; i < diff; i++) //for each less indent add dedent token to queue
                {
                    indentQ.add(new Token(TokenTypes.DEDENT, "\t", rowPos, colPos));
                }
            }

            indentLevel = indents; //update current indent level
            startLine = false;
            if(!indentQ.isEmpty()) //if the queue isnt empty 
            {
                return indentQ.removeFirst();
            }

            skipSpace(); //skip spaces after indents
            if(end())//if at end create EOS token
            {
                if(indentLevel > 0)
                {
                    indentLevel--;
                    return new Token(TokenTypes.DEDENT, "", rowPos, colPos);
                }
                return new Token(TokenTypes.EOS, "", rowPos, colPos);
            }
        }
        
        int row = rowPos;
        int col = colPos;
        char curr = resume();

        //This switch creates and maps tokens.
        switch(curr)
        {
            case '+': return new Token(TokenTypes.PLUS, "+", row, col);
            case '-': return new Token(TokenTypes.MINUS, "-", row, col);
            case '*': return new Token(TokenTypes.MULTI,  "*", row, col);
            case '/': 
                //handels case of '/=' not equal to
                if(!end() && currChar() == '=')
                {
                    resume();
                    return new Token(TokenTypes.NE, "/=", row, col);
                }
                //otherwise simply return division token
                return new Token(TokenTypes.DIV, "/", row, col);
            case '(': return new Token(TokenTypes.LEFTPAR, "(", row, col);
            case ')': return new Token(TokenTypes.RIGHTPAR, ")", row, col);
            case '\n': return new Token(TokenTypes.EOL, "" + curr, row, col);
            case ':':
                //handles case of ':=' assignment
                if(!end() && currChar() == '=')
                {
                    resume();
                    return new Token(TokenTypes.ASSIGN, ":=", row, col);
                }
                //otherwise simply return colon token
                return new Token(TokenTypes.COLON, ":", row, col);
            case '<':
                //first handle <= less than or equal to
                if(!end() && currChar() == '=')
                {
                    resume();
                    return new Token(TokenTypes.LE, "<=", row, col);
                }
                //otherwise return less than token
                return new Token(TokenTypes.LT, "<", row, col);
            case '>':
                //first handle >= greater than or equal to
                if(!end() && currChar() == '=')
                {
                    resume();
                    return new Token(TokenTypes.GE, ">=", row, col);
                }
                //otherwise return greater than token
                return new Token(TokenTypes.GT, ">", row, col);
            case '=':
                return new Token(TokenTypes.EQ, "=", row, col);
            default:
                if(Character.isDigit(curr))//Concatenats multiple digits
                {
                    String num = "" + curr;
                    while(!end() && Character.isDigit(currChar()))
                    {
                        num = num + resume();
                    }
                    return new Token(TokenTypes.INTLIT, num, row, col);
                }

                //if not digit, checks for identifier and statements
                if(Character.isLetter(curr))
                {
                    String id = "" + curr;
                    //while not at end and current character is letter or digit, concatenate to id
                    while(!end() && Character.isLetterOrDigit(currChar()))
                    {
                        id = id + resume();
                    }
                    String statement = id.toLowerCase();

                    if(statement.equals("let")) //let statement
                    {
                        return new Token(TokenTypes.LET, id, row, col);
                    }
                    if(statement.equals("display")) //display statement
                    {
                        return new Token(TokenTypes.DISPLAY, id, row, col);
                    }
                    if(statement.equals("input")) //input statement
                    {
                        return new Token(TokenTypes.INPUT, id, row, col);
                    }
                    if(statement.equals("if")) //if statement
                    {
                        return new Token(TokenTypes.IF, id, row, col);
                    }
                    if(statement.equals("else")) //else statement
                    {
                        return new Token(TokenTypes.ELSE, id, row, col);
                    }
                    if(statement.equals("elif")) //elif statement
                    {
                        return new Token(TokenTypes.ELIF, id, row, col);
                    }
                    if(statement.equals("while")) //while statement
                    {
                        return new Token(TokenTypes.WHILE, id, row, col);
                    }
                    if(statement.equals("for")) //for statement
                    {
                        return new Token(TokenTypes.FOR, id, row, col);
                    }
                    if(statement.equals("in")) //in statement
                    {
                        return new Token(TokenTypes.IN, id, row, col);
                    }
                    //if not a statement must be identifier
                    return new Token(TokenTypes.ID, id, row, col);
                }
                //Error for invalid chracters
                throw new LexException("Character '" + curr + "' at row " + row + ", col " + col + " is not valid.");
        }
    }
}
