public final class Token {
    private final TokenTypes type;
    private final String lexeme;
    private final int rowPos;
    private final int colPos;

    //Token constructor with 4 components
    public Token(TokenTypes type, String lexeme, int row, int col)
    {
        if(type == null || lexeme == null)
        throw new IllegalArgumentException("Token or Lexeme cannot be null");
        if(row < 1 || col < 1)
        throw new IllegalArgumentException("Row or Col cannot be less than 1");

        this.type = type;
        this.lexeme = lexeme;
        this.rowPos = row;
        this.colPos = col;
    }

    public TokenTypes getType()
    {
        return type;
    }
    public String getLexeme()
    {
        return lexeme;
    }
    public int getRowPos()
    {
        return rowPos;
    }
    public int getColPos()
    {
        return colPos;
    }
}
