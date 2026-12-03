SRC := $(shell find src -maxdepth 10 -type f -name "*.java")
OUT := out
PACKAGE := com.craftinginterpreters.lox
ENTRY_CLASS := Lox
ARGUMENTS :=

.PHONY: build run clean

build:
	mkdir -p out
	javac -d out $(SRC)

run: build
	java -cp $(OUT) $(PACKAGE).$(ENTRY_CLASS) $(ARGUMENTS)

clean:
	rm -rf out
