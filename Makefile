# Caminho do JavaFX SDK
JAVAFX_HOME="C:\javafx-sdk-22.0.1\lib"
# Caminho do mysql connector
JDBC_DRIVER=C:\postgree-jdbc-driver\postgresql-42.7.7.jar

# Opções de compilação
JAVAC=javac
JAVA=java
JAVAC_FLAGS=--module-path $(JAVAFX_HOME) --add-modules javafx.controls,javafx.media -cp $(JDBC_DRIVER)
JAVA_FLAGS=--module-path $(JAVAFX_HOME) --add-modules javafx.controls,javafx.media

# Arquivo principal
MAIN=src.app.BlackjackSlot
# Solução para linux
# SOURCES=$(shell find src -name "*.java") 
# Windows
SOURCES := $(wildcard src/**/*.java)
BIN_DIR=bin


# Alvos
all: compile run

compile:
	$(JAVAC) -d $(BIN_DIR) $(JAVAC_FLAGS) $(SOURCES)

run:
	$(JAVA) -cp $(BIN_DIR);$(JDBC_DRIVER) $(JAVA_FLAGS) $(MAIN)

clean:
	rm -rf $(BIN_DIR)/*.class