import java.nio.file.*;

public final class Main
{
    public static void main(String[] args)
    {
        if(args.length != 1)//Ensures file is provided
        {
            System.out.println("Error, no file provided");
            return;
        }
        try
        {
            String source = Files.readString(Path.of(args[0]));
            LexicalAnalyzer lex = new LexicalAnalyzer(source);
            Parser parser = new Parser(lex);
            ParseTree tree = parser.parseTree(); //creates tree
            tree.execute(); //executes instead of evaluates
        }catch(Exception ex)//catches syntax errors
        {
            System.out.println("SYNTAX ERROR: " + ex.getMessage());
        }
    }
}
