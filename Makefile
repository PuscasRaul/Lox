SRC := $(shell find src -maxdepth 10 -type f -name "*.java")
OUT := out
PACKAGE := com.craftinginterpreters.lox
ENTRY_CLASS := Lox
ARGUMENTS := ./input.txt

GENERATION_SCRIPT_PKG := com.craftinginterpreters.tool
GENERATION_SCRIPT := GenerateAst
GENERATION_SCRIPT_ARG := ./src/com/craftinginterpreters/lox/


.PHONY: build run clean

build:
	mkdir -p out
	javac -d out $(SRC)

run: build
	java -cp $(OUT) $(PACKAGE).$(ENTRY_CLASS) $(ARGUMENTS)

debug: build
	jdb -classpath $(OUT) -sourcepath src $(PACKAGE).$(ENTRY_CLASS) $(ARGUMENTS)

script: build
	java -cp $(OUT) $(GENERATION_SCRIPT_PKG).$(GENERATION_SCRIPT) $(GENERATION_SCRIPT_ARG)

clean:
	rm -rf out
