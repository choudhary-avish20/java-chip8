# Java CHIP-8 Emulator

A simple CHIP-8 emulator implemented in Java Swing. It provides a 64x32 display,
keyboard input, opcode execution, and CHIP-8 delay and sound timers.

## Features

- 64x32 monochrome display with a 12x pixel scale
- Standard CHIP-8 hexadecimal keypad
- CHIP-8 font data at memory address `0x50`
- Random number and sprite drawing support
- Delay and sound timers
- Loads ROM data at memory address `0x200`

## Requirements

- JDK 8 or newer
- A desktop environment that supports Java Swing

Check your Java installation:

```bash
java -version
javac -version
```

## Run

From the project root, compile the Java sources:

```bash
javac *.java
```

Start the emulator:

```bash
java app
```

Run the commands from the directory that contains `app.java`, `opcodes.java`,
and `SwingDisplay.java`. The emulator window automatically loads
`roms/r3` and begins running it.

To keep the repository clean, remove compiled class files after a run:

```bash
rm -f *.class
```

## ROM Selection

ROM files are loaded from paths relative to the current working directory.
The emulator currently loads `roms/r3` from `main()`. To run another ROM,
change this line in `app.java`:

```java
emulator.loadROM("roms/r3");
```

For example:

```java
emulator.loadROM("roms/IBM_Logo.ch8");
```

Available ROM files in this repository:

- `roms/r1`
- `roms/r2`
- `roms/r3`
- `roms/IBM_Logo.ch8`

## Controls

The CHIP-8 keypad is mapped as follows:

```text
CHIP-8 keypad     Keyboard
1  2  3  C        1  2  3  4
4  5  6  D        Q  W  E  R
7  8  9  E        A  S  D  F
A  0  B  F        Z  X  C  V
```

Use the exact mapped keys when a ROM asks for input.

## Project Files

- `app.java` - emulator entry point and display loop
- `opcodes.java` - CHIP-8 state and opcode implementations
- `SwingDisplay.java` - Swing window and keypad handling
- `roms/` - sample ROM files
