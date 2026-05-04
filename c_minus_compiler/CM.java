/*
I IMPLEEMNEETD like when -a save to file ayyyy
I added the -s flag to save the symbol table to a file as well
I implemneted the -c flag 
  Created by: Mone, fatima
  File Name: CM.java
  To Build: 
  After the Scanner.java, tiny.flex, and tiny.cup have been processed, do:
    javac CM.java
  
  To Run: 
    java -classpath /usr/share/java/cup.jar:. CM gcd.tiny

  where gcd.tiny is an test input file for the tiny language.
*/
   
import java.io.*;
import absyn.*;

public class CM {

  public static void main(String argv[]) {

    boolean printTree = false;
    boolean printSym = false;
    boolean generateCode = false;
    String filename = null;

    try {

      /* parse command line arguments */
      for (int i = 0; i < argv.length; i++) {
        if (argv[i].equals("-a")) {
          printTree = true;
        } 
        else if (argv[i].equals("-s")) {
          printSym = true;
        } 
        else if (argv[i].equals("-c")) {
          generateCode = true;
        }
        else {
          filename = argv[i];
        }
      }

      if (filename == null) {
        System.err.println("Usage: java CM <file> [-a] [-s] [-c]");
        return;
      }

      /* run parser */
      parser p = new parser(new Lexer(new FileReader(filename)));
      java_cup.runtime.Symbol parseResult = p.parse();

      if (parser.syntaxErrorOccurred || parseResult == null || parseResult.value == null) {
        System.err.println("Syntax errors detected - exiting");
        System.exit(1);
      }

      Program result = (Program)(parseResult.value);

      System.out.println("Parsing successful: " + filename);

      //ast ouput
      if (printTree) {
        String astFile = filename.replace(".cm", ".ast");

        PrintWriter out = new PrintWriter(new FileWriter(astFile));
        ShowTreeVisitor visitor = new ShowTreeVisitor(out);

        result.accept(visitor);
        out.close();

        System.out.println("AST written to: " + astFile);
      }

      //always run semantic analysis to check for errors before code generation
      String symFile = filename.replace(".cm", ".sym");
      PrintWriter symOut = new PrintWriter(new FileWriter(symFile));

      SemanticAnalyzer sem = new SemanticAnalyzer(symOut);
      result.accept(sem);

      symOut.close();

      if (sem.hasErrors()) {
        System.err.println("Semantic errors detected - exiting");
        System.exit(1);
      }

      if (printSym) {
        System.out.println("Symbol table written to: " + symFile);
      }

      //code generation
      if (generateCode) {
        String tmFile = filename.replace(".cm", ".tm");

        PrintWriter out = new PrintWriter(new FileWriter(tmFile));
        CodeGenerator codeGen = new CodeGenerator(out);

        result.accept(codeGen);

        out.close();

        System.out.println("TM code written to: " + tmFile);
      }

    } catch (Exception e) {
      System.err.println("Error: " + e.getMessage());
      e.printStackTrace();
    }
  }
}