# Compiler part
JAVA=java
JAVAC=javac
JFLEX=jflex
CLASSPATH=-cp /usr/share/java/cup.jar:.
CUP=$(JAVA) $(CLASSPATH) java_cup.Main

# TM Simulator part
CC = gcc
CFLAGS = 

# Default target - builds both compiler and TM simulator
all: CM.class tm

# Compiler targets
CM.class: absyn/*.java parser.java sym.java Lexer.java ShowTreeVisitor.java CodeGenerator.java SemanticAnalyzer.java Scanner.java CM.java
	@$(JAVAC) $(CLASSPATH) $^

%.class: %.java
	@$(JAVAC) $(CLASSPATH) $^

Lexer.java: cminus.flex
	@$(JFLEX) cminus.flex

parser.java: cminus.cup
	@$(CUP) -expect 20 cminus.cup

# TM Simulator target
tm: tm.c
	$(CC) $(CFLAGS) tm.c -o tm

# Clean everything
clean:
	rm -f parser.java Lexer.java sym.java *.class absyn/*.class tests/*.tm tests/*.ast tests/*.sym *~
	-rm -f tm

# Clean only compiler-generated files
clean-compiler:
	rm -f parser.java Lexer.java sym.java *.class absyn/*.class tests/*.ast tests/*.sym *~

# Clean only TM simulator
clean-tm:
	-rm -f tm

# Run a test program (example)
test: CM.class tm
	java -cp /usr/share/java/cup.jar:. CM -c tests/gcd.cm
	./tm tests/gcd.tm

# Run with -a flag
test-ast: CM.class
	java -cp /usr/share/java/cup.jar:. CM -a tests/gcd.cm

# Run with -s flag
test-sym: CM.class
	java -cp /usr/share/java/cup.jar:. CM -s tests/gcd.cm

# Run with -c flag (code generation)
test-code: CM.class
	java -cp /usr/share/java/cup.jar:. CM -c tests/gcd.cm

# Help target
help:
	@echo "Available targets:"
	@echo "  make           - Build compiler and TM simulator"
	@echo "  make clean     - Remove all generated files"
	@echo "  make test      - Run compiler on gcd.cm and execute TM code"
	@echo "  make test-ast  - Generate AST only"
	@echo "  make test-sym  - Generate symbol table only"
	@echo "  make test-code - Generate TM code only"