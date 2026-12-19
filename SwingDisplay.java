import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SwingDisplay extends JPanel {
    private static final int VIDEO_WIDTH = 64;
    private static final int VIDEO_HEIGHT = 32;
    private static final int SCALE = 12; // 768 x 384 window

    // 1D framebuffer matching
    private final boolean[] display = new boolean[CHIP8_WIDTH * CHIP8_HEIGHT];

    // Sample 4x5 sprite ("0" shape) from earlier
    private final int[] sprite = { 0xF0, 0x90, 0x90, 0x90, 0xF0 };
    private int spriteX = 8;
    private int spriteY = 8;

    public SwingDisplay() {
        setPreferredSize(new Dimension(CHIP8_WIDTH * SCALE, CHIP8_HEIGHT * SCALE));
        setBackground(Color.BLACK);
        setFocusable(true);

        // Basic keyboard test: WASD or Arrow keys move the sprite
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W, KeyEvent.VK_UP    -> spriteY = (spriteY - 1 + CHIP8_HEIGHT) % CHIP8_HEIGHT;
                    case KeyEvent.VK_S, KeyEvent.VK_DOWN  -> spriteY = (spriteY + 1) % CHIP8_HEIGHT;
                    case KeyEvent.VK_A, KeyEvent.VK_LEFT  -> spriteX = (spriteX - 1 + CHIP8_WIDTH) % CHIP8_WIDTH;
                    case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> spriteX = (spriteX + 1) % CHIP8_WIDTH;
                }
                drawTestFrame();
                repaint();
            }
        });

        drawTestFrame();
    }

    private  void clear_screen(){
        for (int i = 0; i < display.length; i++) {
            display[i] = false;
        }
    }

    private void drawTestFrame() {
        // Clear framebuffer (like 00E0)
        clear_screen();
        // Draw sprite using XOR (like Dxyn)
        for (int row = 0; row < sprite.length; row++) {
            int spriteByte = sprite[row];
            int py = (spriteY + row) % CHIP8_HEIGHT;

            for (int bit = 0; bit < 8; bit++) {
                boolean pixelOn = (spriteByte & (0x80 >> bit)) != 0;
                if (pixelOn) {
                    int px = (spriteX + bit) % CHIP8_WIDTH;
                    display[py * CHIP8_WIDTH + px] ^= true;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);

        for (int y = 0; y < CHIP8_HEIGHT; y++) {
            for (int x = 0; x < CHIP8_WIDTH; x++) {
                if (display[y * CHIP8_WIDTH + x]) {
                    g.fillRect(x * SCALE, y * SCALE, SCALE, SCALE);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("CHIP-8 Swing Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            SwingDisplay screen = new SwingDisplay();
            frame.add(screen);
            frame.pack();
            frame.setLocationRelativeTo(null); // Center on screen
            frame.setVisible(true);

            screen.requestFocusInWindow();
        });
    }
}