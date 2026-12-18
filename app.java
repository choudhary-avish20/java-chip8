import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

/**
 * Hello world!
 */
public class app {
    private short opcode;
    private final int[] memory = new int[4096];
    private final char[] V = new char[16];
    private short I;
    private short pc;
    private final char[] gfx = new char[64*32];
    private char delay_timer;
    private char sound_timer;
    private final char[] stack = new char[16];
    private short sp;
    private final char[] key = new char[16];

    // start address to load ROMs
    private final int START_ADDRESS = 0x200;

    char[] chip8_fonts ={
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
        0xF0, 0x80, 0xF0, 0x80, 0x80 };

    private void chip_initialize() {
        opcode = 0;
        pc = START_ADDRESS;
        I = 0;
        sp = 0;
        delay_timer = 0;
        sound_timer = 0;

        Arrays.fill(memory, '\0');
        Arrays.fill(V, '\0');
        Arrays.fill(gfx, '\0');
        Arrays.fill(stack, '\0');
        Arrays.fill(key, '\0');

        for (int i = 0; i <= 80; i++){
            memory[0x50 + i] = chip8_fonts[i];
        }

    }

    private void load_ROM(String filename){
        //creating a buffer to load the rom data into, the rom is hex so we need to read raw bites for correct reading
        try{
            byte[] buffer = Files.readAllBytes(Path.of(filename));
            // System.out.println(buffer[2]);
            for (int i = 0; i < buffer.length; i++) {
                memory[START_ADDRESS + i] = buffer[i] & 0xFF;
            }
        }
        catch(Exception e){
            System.out.println("IOException occurred");
        }
    }

    private int rng(){
        Random r= new Random();
        rand_num = r.nextInt(256);
        return rand_num;
        clear_screen();
    }

    private void execute_opcode(short case_opcode){
        switch(case_opcode){
            case 0x00E0: //Clear the display
                clear_screen();
                break;
            case 0x00EE:// Return from a subroutine
                --sp;
                pc = stack[sp];
                break;
            // case 0x8xy4:
            //create functions and understand the function pointer table implementation, rest is ready
        }
    }

    public static void main(String[] args) {
        System.out.println("Hello !");
        app emulator = new app(); // to resolve static v nonStatic error
        emulator.load_ROM("IBM_Logo.ch8");
    }
}
