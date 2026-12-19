public class opcodes {

    private void OP_00E0(){//Clear the display.
        clear_screen();
    }

    private void OP_00EE(){//Return from a subroutine.
        --sp;
        pc = stack[sp];
    }

    private void OP_1nnn(){//Jump to location nnn.
        int address = opcode & 0x0FFF;
        pc = address;
    }

    private void OP_2nnn(){//Call subroutine at nnn.
        int address = opcode & 0x0FFF;
        stack[sp] = pc;
        ++sp;
        pc = address;
    }

    private void OP_3xkk(){//Skip next instruction if Vx = kk.
        int Vx = (opcode & 0x0F00) >>> 8;
        int byt = opcode & 0x00FF;

        if (registers[Vx] == byt){
            pc += 2;
        }
    }

    private void OP_4xkk(){//Skip next instruction if Vx != kk.
        int Vx = (opcode & 0x0F00) >>> 8;
        int byt = opcode & 0x00FF;
        if (registers[Vx] != byt){
            pc += 2;
        }
    }

    private void OP_5xy0(){//Skip next instruction if Vx = Vy.
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;
        if (registers[Vx] == registers[Vy]){
            pc += 2;
        }
    }

    private void OP_6xkk(){//Set Vx = kk.
        int Vx = (opcode & 0x0F00) >>> 8;
        int byt = opcode & 0x00FF;
        registers[Vx] = byt;
    }

    private void OP_7xkk(){//Set Vx = Vx + kk.
        int Vx = (opcode & 0x0F00) >>> 8;
        int byt = opcode & 0x00FF;
        registers[Vx] += byt;
    }

    private void OP_8xy0(){//Set Vx = Vy.
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;
        registers[Vx] = registers[Vy];
    }

    private void OP_8xy1(){//Set Vx = Vx OR Vy.
        int Vx = (opcode & 0x0F00) >>> 8;
        in Vy = (opcode & 0x00F0) >>> 4;

        registers[Vx] |= registers[Vy];
    }

    private void OP_8xy2(){//Set Vx = Vx AND Vy.
        uint8_t Vx = (opcode & 0x0F00) >>> 8;
        uint8_t Vy = (opcode & 0x00F0) >>> 4;
        registers[Vx] &= registers[Vy];
    }

    void OP_8xy3(){//Set Vx = Vx XOR Vy.
        uint8_t Vx = (opcode & 0x0F00) >>> 8;
        uint8_t Vy = (opcode & 0x00F0) >>> 4;
        registers[Vx] ^= registers[Vy];
    }

    private void OP_8xy4(){
        /*Set Vx = Vx + Vy, set VF = carry.
        The values of Vx and Vy are added together. If the
        result is greater than 8 bits (i.e., > 255,) VF is
        set to 1, otherwise 0. Only the lowest 8 bits of the
        result are kept, and stored in Vx. */
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;

        int sum = registers[Vx] + registers[Vy];

        if (sum > 255)
        {
            registers[0xF] = 1;
        }
        else
        {
            registers[0xF] = 0;
        }

        registers[Vx] = sum & 0xFF;
    }

    private void OP_8xy5(){//Set Vx = Vx - Vy, set VF = NOT borrow.
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;

        if (registers[Vx] > registers[Vy])
        {
            registers[0xF] = 1;
        }
        else
        {
            registers[0xF] = 0;
        }

        registers[Vx] -= registers[Vy];
    }

    private void OP_8xy6(){//Set Vx = Vx SHR 1.
        uint8_t Vx = (opcode & 0x0F00) >>> 8;
        // Save LSB in VF
        registers[0xF] = (registers[Vx] & 0x1);
        registers[Vx] >>>= 1;
    }

    private voidOP_8xy7(){//Set Vx = Vy - Vx, set VF = NOT borrow.
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;

        if (registers[Vy] > registers[Vx]){
            registers[0xF] = 1;
        }
        else{
            registers[0xF] = 0;
        }
        registers[Vx] = registers[Vy] - registers[Vx];
    }

    private void OP_8xyE(){//Set Vx = Vx SHL 1.
        uint8_t Vx = (opcode & 0x0F00) >>> 8;
        // Save MSB in VF
        registers[0xF] = (registers[Vx] & 0x80) >>> 7;
        registers[Vx] <<= 1;
    }

    private void OP_9xy0(){//Skip next instruction if Vx != Vy.
        int Vx = (opcode & 0x0F00) >>> 8;
        int Vy = (opcode & 0x00F0) >>> 4;

        if (registers[Vx] != registers[Vy]){
            pc += 2;
        }
    }

    private void OP_Annn(){//set I = nnn
        uint16_t address = opcode & 0x0FFF;
        index = address;
    }

    private void OP_Bnnn(){//Jump to location nnn + V0.
        uint16_t address = opcode & 0x0FFF;
        pc = registers[0] + address;
    }

    private void OP_Cxkk(){//set Vx = random byte AND kk
        uint8_t Vx = (opcode & 0x0F00) >>> 8;
        uint8_t byt = opcode & 0x00FF;

        registers[Vx] = rng & byt;
    }

    private void OP_Dxyn(){
	int Vx = (opcode & 0x0F00) >>> 8;
	int Vy = (opcode & 0x00F0) >>> 4;
	int height = opcode & 0x000F;

	// Wrap if going beyond screen boundaries
	int xPos = registers[Vx] % VIDEO_WIDTH;
	int yPos = registers[Vy] % VIDEO_HEIGHT;

	registers[0xF] = 0;

	for (int row = 0; row < height; ++row)
	{
		int spriteByte = memory[index + row];

		for (int col = 0; col < 8; ++col)
		{
            int spritePixel = spriteByte & (0x80 >>> col);
            // Clip pixels past the right/bottom edges to prevent ArrayIndexOutOfBoundsException
            int x = xPos + col;
            int y = yPos + row;
            if (x >= VIDEO_WIDTH || y >= VIDEO_HEIGHT) {
                continue;
            }
            int screenIndex = y * VIDEO_WIDTH + x;
			// Sprite pixel is on
			if (spritePixel != 0){
				// Screen pixel also on - collision
				if (video[screenPixel] == 0xFFFFFFFF)
				{
					registers[0xF] = 1;
				}

				// Effectively XOR with the sprite pixel
				video[screenPixel] ^= 0xFFFFFFFF;
			}
		}
	}
}

    private void OP_Ex9E(){//Skip next instruction if key with the value of Vx is pressed.
        int Vx = (opcode & 0x0F00) >>> 8;
        int key = registers[Vx];
        if (keypad[key]){
            pc += 2;
        }
    }

    private void OP_ExA1(){//Skip next instruction if key with the value of Vx is not pressed
        int Vx = (opcode & 0x0F00) >>> 8;
        int key = registers[Vx];
        if (!keypad[key]){
            pc += 2;
        }
    }

    private void OP_Fx07(){//Set Vx = delay timer value.
        int Vx = (opcode & 0x0F00) >>> 8;
        registers[Vx] = delayTimer;
    }

    private void OP_Fx0A(){//Wait for a key press, store the value of the key in Vx.
        int Vx = (opcode & 0x0F00) >>> 8;
        if (keypad[0])
        {
            registers[Vx] = 0;
        }
        else if (keypad[1])
        {
            registers[Vx] = 1;
        }
        else if (keypad[2])
        {
            registers[Vx] = 2;
        }
        else if (keypad[3])
        {
            registers[Vx] = 3;
        }
        else if (keypad[4])
        {
            registers[Vx] = 4;
        }
        else if (keypad[5])
        {
            registers[Vx] = 5;
        }
        else if (keypad[6])
        {
            registers[Vx] = 6;
        }
        else if (keypad[7])
        {
            registers[Vx] = 7;
        }
        else if (keypad[8])
        {
            registers[Vx] = 8;
        }
        else if (keypad[9])
        {
            registers[Vx] = 9;
        }
        else if (keypad[10])
        {
            registers[Vx] = 10;
        }
        else if (keypad[11])
        {
            registers[Vx] = 11;
        }
        else if (keypad[12])
        {
            registers[Vx] = 12;
        }
        else if (keypad[13])
        {
            registers[Vx] = 13;
        }
        else if (keypad[14])
        {
            registers[Vx] = 14;
        }
        else if (keypad[15])
        {
            registers[Vx] = 15;
        }
        else
        {
            pc -= 2;
        }
    }

    private void OP_Fx15(){//Set delay timer = Vx.
        int Vx = (opcode & 0x0F00) >>> 8;
        delayTimer = registers[Vx];
    }

    private void OP_Fx18(){// set sound timer
        int Vx = (opcode & 0x0F00) >>> 8;
        soundTimer = registers[Vx];
    }

    private void OP_Fx1E(){// set I = I + Vx
        int Vx = (opcode & 0x0F00) >>> 8;
        index += registers[Vx];
    }

    private void OP_Fx29(){//Set I = location of sprite for digit Vx.
        int Vx = (opcode & 0x0F00) >>> 8;
        int digit = registers[Vx];
        index = 0x50 + (5 * digit);
    }

    private void OP_Fx33(){//Store BCD representation of Vx in memory locations I, I+1, and I+2.
        int Vx = (opcode & 0x0F00) >>> 8;
        int value = registers[Vx];

        // Ones-place
        memory[index + 2] = value % 10;
        value /= 10;

        // Tens-place
        memory[index + 1] = value % 10;
        value /= 10;

        // Hundreds-place
        memory[index] = value % 10;
    }

    private void OP_Fx55(){//Fx55 - LD [I], Vx
        int Vx = (opcode & 0x0F00) >>> 8;

        for (int i = 0; i <= Vx; ++i){
            memory[index + i] = registers[i];
        }
    }

    private void OP_Fx65(){//Read registers V0 through Vx from memory starting at location I.
        int Vx = (opcode & 0x0F00) >>> 8;

        for (int i = 0; i <= Vx; ++i){
            registers[i] = memory[index + i];
        }
    }
}
