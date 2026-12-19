import java.util.Random;

public class opcodes {
    protected static final int MEMORY_SIZE = 4096;
    protected static final int START_ADDRESS = 0x200;
    protected static final int VIDEO_WIDTH = 64;
    protected static final int VIDEO_HEIGHT = 32;

    protected int opcode;
    protected final int[] memory = new int[MEMORY_SIZE];
    protected final int[] registers = new int[16];
    protected int index;
    protected int pc;
    protected final boolean[] gfx = new boolean[VIDEO_WIDTH * VIDEO_HEIGHT];
    protected int delayTimer;
    protected int soundTimer;
    protected final int[] stack = new int[16];
    protected int sp;
    protected final boolean[] keypad = new boolean[16];
    protected final Random random = new Random();

    protected static final int[] CHIP8_FONT = {
        0xF0, 0x90, 0x90, 0x90, 0xF0,
        0x20, 0x60, 0x20, 0x20, 0x70,
        0xF0, 0x10, 0xF0, 0x80, 0xF0,
        0xF0, 0x10, 0xF0, 0x10, 0xF0,
        0x90, 0x90, 0xF0, 0x10, 0x10,
        0xF0, 0x80, 0xF0, 0x10, 0xF0,
        0xF0, 0x80, 0xF0, 0x90, 0xF0,
        0xF0, 0x10, 0x20, 0x40, 0x40,
        0xF0, 0x90, 0xF0, 0x90, 0xF0,
        0xF0, 0x90, 0xF0, 0x10, 0xF0,
        0xF0, 0x90, 0xF0, 0x90, 0x90,
        0xE0, 0x90, 0xE0, 0x90, 0xE0,
        0xF0, 0x80, 0x80, 0x80, 0xF0,
        0xE0, 0x90, 0x90, 0x90, 0xE0,
        0xF0, 0x80, 0xF0, 0x80, 0xF0,
        0xF0, 0x80, 0xF0, 0x80, 0x80
    };

    protected void initialize() {
        opcode = 0;
        pc = START_ADDRESS;
        index = 0;
        sp = 0;
        delayTimer = 0;
        soundTimer = 0;

        java.util.Arrays.fill(memory, 0);
        java.util.Arrays.fill(registers, 0);
        java.util.Arrays.fill(gfx, false);
        java.util.Arrays.fill(stack, 0);
        java.util.Arrays.fill(keypad, false);

        for (int i = 0; i < CHIP8_FONT.length; i++) {
            memory[0x50 + i] = CHIP8_FONT[i];
        }
    }

    protected void executeCycle() {
        if (pc < 0 || pc > MEMORY_SIZE - 2) {
            return;
        }

        opcode = (memory[pc] << 8) | memory[pc + 1];
        pc += 2;

        switch (opcode & 0xF000) {
            case 0x0000:
                if (opcode == 0x00E0) {
                    OP_00E0();
                } else if (opcode == 0x00EE) {
                    OP_00EE();
                }
                break;
            case 0x1000:
                OP_1nnn();
                break;
            case 0x2000:
                OP_2nnn();
                break;
            case 0x3000:
                OP_3xkk();
                break;
            case 0x4000:
                OP_4xkk();
                break;
            case 0x5000:
                OP_5xy0();
                break;
            case 0x6000:
                OP_6xkk();
                break;
            case 0x7000:
                OP_7xkk();
                break;
            case 0x8000:
                switch (opcode & 0x000F) {
                    case 0x0:
                        OP_8xy0();
                        break;
                    case 0x1:
                        OP_8xy1();
                        break;
                    case 0x2:
                        OP_8xy2();
                        break;
                    case 0x3:
                        OP_8xy3();
                        break;
                    case 0x4:
                        OP_8xy4();
                        break;
                    case 0x5:
                        OP_8xy5();
                        break;
                    case 0x6:
                        OP_8xy6();
                        break;
                    case 0x7:
                        OP_8xy7();
                        break;
                    case 0xE:
                        OP_8xyE();
                        break;
                }
                break;
            case 0x9000:
                OP_9xy0();
                break;
            case 0xA000:
                OP_Annn();
                break;
            case 0xB000:
                OP_Bnnn();
                break;
            case 0xC000:
                OP_Cxkk();
                break;
            case 0xD000:
                OP_Dxyn();
                break;
            case 0xE000:
                if ((opcode & 0x00FF) == 0x9E) {
                    OP_Ex9E();
                } else if ((opcode & 0x00FF) == 0xA1) {
                    OP_ExA1();
                }
                break;
            case 0xF000:
                switch (opcode & 0x00FF) {
                    case 0x07:
                        OP_Fx07();
                        break;
                    case 0x0A:
                        OP_Fx0A();
                        break;
                    case 0x15:
                        OP_Fx15();
                        break;
                    case 0x18:
                        OP_Fx18();
                        break;
                    case 0x1E:
                        OP_Fx1E();
                        break;
                    case 0x29:
                        OP_Fx29();
                        break;
                    case 0x33:
                        OP_Fx33();
                        break;
                    case 0x55:
                        OP_Fx55();
                        break;
                    case 0x65:
                        OP_Fx65();
                        break;
                }
                break;
        }
    }

    protected void OP_00E0() {
        java.util.Arrays.fill(gfx, false);
    }

    protected void OP_00EE() {
        if (sp > 0) {
            sp--;
            pc = stack[sp];
        }
    }

    protected void OP_1nnn() {
        pc = opcode & 0x0FFF;
    }

    protected void OP_2nnn() {
        if (sp >= stack.length) {
            return;
        }
        stack[sp] = pc;
        sp++;
        pc = opcode & 0x0FFF;
    }

    protected void OP_3xkk() {
        int vx = (opcode & 0x0F00) >>> 8;
        int byteValue = opcode & 0x00FF;
        if (registers[vx] == byteValue) {
            pc += 2;
        }
    }

    protected void OP_4xkk() {
        int vx = (opcode & 0x0F00) >>> 8;
        int byteValue = opcode & 0x00FF;
        if (registers[vx] != byteValue) {
            pc += 2;
        }
    }

    protected void OP_5xy0() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        if (registers[vx] == registers[vy]) {
            pc += 2;
        }
    }

    protected void OP_6xkk() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[vx] = opcode & 0x00FF;
    }

    protected void OP_7xkk() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[vx] = (registers[vx] + (opcode & 0x00FF)) & 0xFF;
    }

    protected void OP_8xy0() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[vx] = registers[vy];
    }

    protected void OP_8xy1() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[vx] = (registers[vx] | registers[vy]) & 0xFF;
    }

    protected void OP_8xy2() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[vx] = (registers[vx] & registers[vy]) & 0xFF;
    }

    protected void OP_8xy3() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[vx] = (registers[vx] ^ registers[vy]) & 0xFF;
    }

    protected void OP_8xy4() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        int sum = registers[vx] + registers[vy];
        registers[0xF] = sum > 255 ? 1 : 0;
        registers[vx] = sum & 0xFF;
    }

    protected void OP_8xy5() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[0xF] = registers[vx] >= registers[vy] ? 1 : 0;
        registers[vx] = (registers[vx] - registers[vy]) & 0xFF;
    }

    protected void OP_8xy6() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[0xF] = registers[vx] & 0x1;
        registers[vx] = (registers[vx] >>> 1) & 0xFF;
    }

    protected void OP_8xy7() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        registers[0xF] = registers[vy] >= registers[vx] ? 1 : 0;
        registers[vx] = (registers[vy] - registers[vx]) & 0xFF;
    }

    protected void OP_8xyE() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[0xF] = (registers[vx] & 0x80) >>> 7;
        registers[vx] = (registers[vx] << 1) & 0xFF;
    }

    protected void OP_9xy0() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        if (registers[vx] != registers[vy]) {
            pc += 2;
        }
    }

    protected void OP_Annn() {
        index = opcode & 0x0FFF;
    }

    protected void OP_Bnnn() {
        pc = (opcode & 0x0FFF) + registers[0];
    }

    protected void OP_Cxkk() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[vx] = random.nextInt(256) & (opcode & 0x00FF);
    }

    protected void OP_Dxyn() {
        int vx = (opcode & 0x0F00) >>> 8;
        int vy = (opcode & 0x00F0) >>> 4;
        int height = opcode & 0x000F;
        int xPos = registers[vx] % VIDEO_WIDTH;
        int yPos = registers[vy] % VIDEO_HEIGHT;
        registers[0xF] = 0;

        for (int row = 0; row < height; row++) {
            int spriteAddress = index + row;
            if (spriteAddress < 0 || spriteAddress >= MEMORY_SIZE) {
                continue;
            }
            int spriteByte = memory[spriteAddress];

            for (int col = 0; col < 8; col++) {
                if ((spriteByte & (0x80 >>> col)) == 0) {
                    continue;
                }
                int x = (xPos + col) % VIDEO_WIDTH;
                int y = (yPos + row) % VIDEO_HEIGHT;
                int screenIndex = y * VIDEO_WIDTH + x;
                if (gfx[screenIndex]) {
                    registers[0xF] = 1;
                }
                gfx[screenIndex] = !gfx[screenIndex];
            }
        }
    }

    protected void OP_Ex9E() {
        int vx = (opcode & 0x0F00) >>> 8;
        int key = registers[vx] & 0xFF;
        if (key < 16 && keypad[key]) {
            pc += 2;
        }
    }

    protected void OP_ExA1() {
        int vx = (opcode & 0x0F00) >>> 8;
        int key = registers[vx] & 0xFF;
        if (key >= 16 || !keypad[key]) {
            pc += 2;
        }
    }

    protected void OP_Fx07() {
        int vx = (opcode & 0x0F00) >>> 8;
        registers[vx] = delayTimer;
    }

    protected void OP_Fx0A() {
        int vx = (opcode & 0x0F00) >>> 8;
        for (int key = 0; key < keypad.length; key++) {
            if (keypad[key]) {
                registers[vx] = key;
                return;
            }
        }
        pc -= 2;
    }

    protected void OP_Fx15() {
        int vx = (opcode & 0x0F00) >>> 8;
        delayTimer = registers[vx];
    }

    protected void OP_Fx18() {
        int vx = (opcode & 0x0F00) >>> 8;
        soundTimer = registers[vx];
    }

    protected void OP_Fx1E() {
        int vx = (opcode & 0x0F00) >>> 8;
        index += registers[vx];
    }

    protected void OP_Fx29() {
        int vx = (opcode & 0x0F00) >>> 8;
        int digit = registers[vx] & 0x0F;
        index = 0x50 + (5 * digit);
    }

    protected void OP_Fx33() {
        int vx = (opcode & 0x0F00) >>> 8;
        int value = registers[vx] & 0xFF;
        if (index >= 0 && index + 2 < MEMORY_SIZE) {
            memory[index] = value / 100;
            memory[index + 1] = (value / 10) % 10;
            memory[index + 2] = value % 10;
        }
    }

    protected void OP_Fx55() {
        int vx = (opcode & 0x0F00) >>> 8;
        for (int i = 0; i <= vx; i++) {
            if (index + i < MEMORY_SIZE) {
                memory[index + i] = registers[i] & 0xFF;
            }
        }
    }

    protected void OP_Fx65() {
        int vx = (opcode & 0x0F00) >>> 8;
        for (int i = 0; i <= vx; i++) {
            if (index + i < MEMORY_SIZE) {
                registers[i] = memory[index + i] & 0xFF;
            }
        }
    }

    protected void tickTimers() {
        if (delayTimer > 0) {
            delayTimer--;
        }
        if (soundTimer > 0) {
            soundTimer--;
        }
    }
}
