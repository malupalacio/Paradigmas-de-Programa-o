# Nome do arquivo principal
MAIN = GameView

# Lista de arquivos-fonte
SOURCES = GameController.java IntroView.java GameView.java Board.java Square.java Player.java Property.java ColorUtils.java

# Compilador e flags
JAVAC = javac
JAVA = java
JFLAGS = -g
RUN_FLAGS = -Dswing.defaultlaf=com.sun.java.swing.plaf.gtk.GTKLookAndFeel

# Alvo para compilar todos os arquivos .java
all: $(SOURCES)
	$(JAVAC) $(JFLAGS) $(SOURCES)

# Alvo para executar o programa principal
run: all
	$(JAVA) $(RUN_FLAGS) $(MAIN)

# Alvo para limpar arquivos .class
clean:
	rm -f *.class
